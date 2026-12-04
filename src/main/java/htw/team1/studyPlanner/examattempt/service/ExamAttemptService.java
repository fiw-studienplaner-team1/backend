package htw.team1.studyPlanner.examattempt.service;

import htw.team1.studyPlanner.enrollment.entity.Enrollment;
import htw.team1.studyPlanner.exception.InvalidRequestException;
import htw.team1.studyPlanner.enrollment.repository.EnrollmentRepository;
import htw.team1.studyPlanner.enums.ExamStatus;
import htw.team1.studyPlanner.enums.ModuleExamStatus;
import htw.team1.studyPlanner.examattempt.dto.ExamAttemptRequestDTO;
import htw.team1.studyPlanner.examattempt.dto.ExamAttemptResponseDTO;
import htw.team1.studyPlanner.examattempt.dto.ExamAttemptUpdateDTO;
import htw.team1.studyPlanner.examattempt.dto.ModuleAttemptsResponseDTO;
import htw.team1.studyPlanner.examattempt.entity.ExamAttempt;
import htw.team1.studyPlanner.examattempt.repository.ExamAttemptRepository;
import htw.team1.studyPlanner.exception.ConflictException;
import htw.team1.studyPlanner.exception.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
@Transactional
public class ExamAttemptService {
    //TODO: Durch die eingeloggte Studentin ersetzen, sobald der Login fertig ist
    private static final Long TEST_STUDENT_ID = 1L;
    private static final int MAX_ATTEMPTS = 4;

    private static final Logger LOG = LoggerFactory.getLogger(ExamAttemptService.class);

    private final ExamAttemptRepository examAttemptRepository;
    private final EnrollmentRepository enrollmentRepository;

    public ExamAttemptService(ExamAttemptRepository examAttemptRepository,
                              EnrollmentRepository enrollmentRepository) {
        this.examAttemptRepository = examAttemptRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    @Transactional(readOnly = true)

    //GET: laedt alle Belegungen der Test-Studentin mit vorhandenen Pruefungsversuchen
    public List<ModuleAttemptsResponseDTO> getAllExamAttempts() {
        List<ExamAttempt> allExamAttempts = examAttemptRepository.
                findByEnrollmentSemesterPlanUserIdOrderByEnrollmentIdAscAttemptNumberAsc(TEST_STUDENT_ID);
        if (allExamAttempts.isEmpty()) {
            return List.of();
        }

        Map<Enrollment, List<ExamAttempt>> groupedByEnrollment = new LinkedHashMap<>();
        for (ExamAttempt examAttempt : allExamAttempts) {
            groupedByEnrollment
                    .computeIfAbsent(examAttempt.getEnrollment(), k -> new ArrayList())
                    .add(examAttempt);
        }

        List<ModuleAttemptsResponseDTO> result = new ArrayList<>();
        for (Map.Entry<Enrollment, List<ExamAttempt>> entry : groupedByEnrollment.entrySet()) {
            result.add(toModuleResponse(entry.getKey(), entry.getValue()));
        }
        return result;
    }

    // 2. GET /enrollments/{enrollmentId}/exam-attempts - laedt alle Versuche einer einzelnen Belegung
    @Transactional(readOnly = true)
    public ModuleAttemptsResponseDTO getExamAttemptsForEnrollment(Long enrollmentId) {
        Enrollment enrollment = findEnrollmentOfStudent(enrollmentId);
        List<ExamAttempt> attempts = examAttemptRepository
                .findByEnrollmentIdOrderByAttemptNumberAsc(enrollmentId);
        return toModuleResponse(enrollment, attempts);
    }

    // 3. POST /enrollments/{enrollmentId}/exam-attempts - legt einen neuen Pruefungsversuch an
    public ExamAttemptResponseDTO createExamAttempt(Long enrollmentId, ExamAttemptRequestDTO request) {
        Enrollment enrollment = findEnrollmentOfStudent(enrollmentId);
        List<ExamAttempt> existingAttempts = examAttemptRepository
                .findByEnrollmentIdOrderByAttemptNumberAsc(enrollmentId);

        // Regel 1: Wurde das Modul schon bestanden, darf kein weiterer Versuch angelegt werden
        boolean alreadyPassed = existingAttempts.stream()
                .anyMatch(a -> a.getStatus() == ExamStatus.BESTANDEN);
        if (alreadyPassed) {
            throw new ConflictException("Modul ist bereits bestanden. Es kann kein weiterer Versuch angelegt werden.");
        }

        // Regel 2: Maximale Versuchsanzahl nicht ueberschreiten
        if (existingAttempts.size() >= MAX_ATTEMPTS) {
            throw new ConflictException("Maximale Anzahl von " + MAX_ATTEMPTS + " Pruefungsversuchen erreicht.");
        }

        // Regel 3: Naechste Versuchsnummer muss lueckenlos fortlaufen (1, 2, 3, ...)
        int expectedAttemptNumber = existingAttempts.size() + 1;
        if (request.attemptNumber() != expectedAttemptNumber) {
            throw new InvalidRequestException(
                    "Ungueltige Versuchsnummer: Erwartet wurde Versuch " + expectedAttemptNumber + ".");
        }

        // Regel 4: Status aus Note und passed-Flag ableiten & gegen Modul-Benotung pruefen
        ExamStatus status = resolveAndValidateStatus(enrollment, request.grade(), request.passed());

        ExamAttempt attempt = new ExamAttempt();
        attempt.setEnrollment(enrollment);
        attempt.setAttemptNumber(request.attemptNumber());
        attempt.setGrade(request.grade());
        attempt.setStatus(status);

        ExamAttempt saved = examAttemptRepository.save(attempt);
        LOG.info("Pruefungsversuch {} (Versuch #{}) fuer Belegung {} angelegt",
                saved.getId(), saved.getAttemptNumber(), enrollmentId);

        return toAttemptResponse(saved);
    }

    // 4. PUT /exam-attempts/{id} - aktualisiert Note & Status eines bestehenden Versuchs
    public ExamAttemptResponseDTO updateExamAttempt(Long id, ExamAttemptUpdateDTO request) {
        ExamAttempt attempt = findAttemptOfStudent(id);
        Enrollment enrollment = attempt.getEnrollment();

        ExamStatus newStatus = resolveAndValidateStatus(enrollment, request.grade(), request.passed());

        attempt.setGrade(request.grade());
        attempt.setStatus(newStatus);

        // Alle Versuche der Belegung laden (mit dem geaenderten Status) und Reihenfolge pruefen
        List<ExamAttempt> attempts = examAttemptRepository
                .findByEnrollmentIdOrderByAttemptNumberAsc(enrollment.getId());
        validateAttemptSequence(attempts);

        ExamAttempt saved = examAttemptRepository.save(attempt);
        LOG.info("Pruefungsversuch {} aktualisiert (Status: {})", saved.getId(), saved.getStatus());

        return toAttemptResponse(saved);
    }

    // 5. DELETE /exam-attempts/{id} - loescht Versuch und nummeriert verbleibende neu durch (1, 2, ...)
    public void deleteExamAttempt(Long id) {
        ExamAttempt attempt = findAttemptOfStudent(id);
        Long enrollmentId = attempt.getEnrollment().getId();

        examAttemptRepository.delete(attempt);
        examAttemptRepository.flush();

        // Verbleibende Versuche fortlaufend neu durchnummerieren
        List<ExamAttempt> remaining = examAttemptRepository
                .findByEnrollmentIdOrderByAttemptNumberAsc(enrollmentId);

        int number = 1;
        for (ExamAttempt current : remaining) {
            if (current.getAttemptNumber() != number) {
                current.setAttemptNumber(number);
            }
            number++;
        }
        examAttemptRepository.saveAll(remaining);

        LOG.info("Pruefungsversuch {} geloescht und {} verbleibende Versuche neu nummeriert",
                id, remaining.size());
    }

    // --- Hilfsmethoden ---

    private Enrollment findEnrollmentOfStudent(Long enrollmentId) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Belegung " + enrollmentId + " nicht gefunden."));

        if (!enrollment.getSemesterPlan().getUserId().equals(TEST_STUDENT_ID)) {
            throw new ResourceNotFoundException("Belegung " + enrollmentId + " nicht gefunden.");
        }
        return enrollment;
    }

    private ExamAttempt findAttemptOfStudent(Long attemptId) {
        ExamAttempt attempt = examAttemptRepository.findById(attemptId)
                .orElseThrow(() -> new ResourceNotFoundException("Pruefungsversuch " + attemptId + " nicht gefunden."));

        if (!attempt.getEnrollment().getSemesterPlan().getUserId().equals(TEST_STUDENT_ID)) {
            throw new ResourceNotFoundException("Pruefungsversuch " + attemptId + " nicht gefunden.");
        }
        return attempt;
    }

    private ExamStatus resolveAndValidateStatus(Enrollment enrollment, BigDecimal grade, Boolean passed) {
        boolean isGradable = Boolean.TRUE.equals(enrollment.getModuleOffering().getModule().getGradable());

        // Unbenotetes Modul: Note muss null sein
        if (!isGradable && grade != null) {
            throw new InvalidRequestException("Fuer unbenotete Module darf keine Note angegeben werden.");
        }

        // Fall A: Note wurde angegeben -> Status automatisch aus Note ableiten (<= 4.0 bestanden, > 4.0 nicht bestanden)
        if (grade != null) {
            if (grade.compareTo(BigDecimal.ONE) < 0 || grade.compareTo(new BigDecimal("5.0")) > 0) {
                throw new InvalidRequestException("Die Note muss zwischen 1.0 und 5.0 liegen.");
            }
            boolean gradePassed = grade.compareTo(new BigDecimal("4.0")) <= 0;
            if (passed != null && passed != gradePassed) {
                throw new InvalidRequestException("Status 'passed' widerspricht der angegebenen Note.");
            }
            return gradePassed ? ExamStatus.BESTANDEN : ExamStatus.NICHT_BESTANDEN;
        }

        // Fall B: Keine Note angegeben -> nach passed-Flag entscheiden
        if (passed == null) {
            return ExamStatus.BELEGT;
        }
        if (isGradable) {
            throw new InvalidRequestException("Fuer ein benotetes abgeschlossenes Modul muss eine Note angegeben werden.");
        }
        return passed ? ExamStatus.BESTANDEN : ExamStatus.NICHT_BESTANDEN;
    }

    private void validateAttemptSequence(List<ExamAttempt> attempts) {
        attempts.sort(Comparator.comparingInt(ExamAttempt::getAttemptNumber));
        for (int i = 0; i < attempts.size(); i++) {
            ExamAttempt current = attempts.get(i);
            boolean hasFollowingAttempts = i < attempts.size() - 1;

            // Unmoegliche Reihenfolge: Ein frueherer Versuch steht auf BESTANDEN, obwohl danach noch Versuche folgen
            if (current.getStatus() == ExamStatus.BESTANDEN && hasFollowingAttempts) {
                throw new InvalidRequestException(
                        "Ungueltige Versuchsreihenfolge: Versuch " + current.getAttemptNumber()
                                + " kann nicht bestanden sein, wenn danach noch weitere Versuche existieren.");
            }
        }
    }

    private ExamAttemptResponseDTO toAttemptResponse(ExamAttempt attempt) {
        Boolean passed = switch (attempt.getStatus()) {
            case BESTANDEN -> true;
            case NICHT_BESTANDEN -> false;
            default -> null;
        };

        return new ExamAttemptResponseDTO(
                attempt.getId(),
                attempt.getEnrollment().getId(),
                attempt.getAttemptNumber(),
                attempt.getGrade(),
                passed,
                attempt.getStatus()
        );
    }

    private ModuleAttemptsResponseDTO toModuleResponse(Enrollment enrollment, List<ExamAttempt> attempts) {
        attempts.sort(Comparator.comparingInt(ExamAttempt::getAttemptNumber));

        List<ExamAttemptResponseDTO> attemptDtos = attempts.stream()
                .map(this::toAttemptResponse)
                .toList();

        int usedAttempts = attempts.size();
        int remainingAttempts = Math.max(0, MAX_ATTEMPTS - usedAttempts);

        boolean passed = attempts.stream().anyMatch(a -> a.getStatus() == ExamStatus.BESTANDEN);
        ModuleExamStatus moduleExamStatus;
        if (passed) {
            moduleExamStatus = ModuleExamStatus.BESTANDEN;
        } else if (remainingAttempts == 0) {
            moduleExamStatus = ModuleExamStatus.ENDGUELTIG_NICHT_BESTANDEN;
        } else {
            moduleExamStatus = ModuleExamStatus.OFFEN;
        }

        boolean critical = !passed && remainingAttempts == 1;

        var module = enrollment.getModuleOffering().getModule();
        return new ModuleAttemptsResponseDTO(
                enrollment.getId(),
                module.getModuleNumber(),
                module.getName(),
                module.getGradable(),
                usedAttempts,
                remainingAttempts,
                moduleExamStatus,
                critical,
                attemptDtos
        );
    }






}
