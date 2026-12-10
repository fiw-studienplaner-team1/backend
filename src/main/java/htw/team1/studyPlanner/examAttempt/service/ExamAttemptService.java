package htw.team1.studyPlanner.examAttempt.service;

import htw.team1.studyPlanner.enrollment.entity.Enrollment;
import htw.team1.studyPlanner.enums.Grade;
import htw.team1.studyPlanner.exception.InvalidRequestException;
import htw.team1.studyPlanner.enrollment.repository.EnrollmentRepository;
import htw.team1.studyPlanner.enums.ExamStatus;
import htw.team1.studyPlanner.enums.ModuleExamStatus;
import htw.team1.studyPlanner.examAttempt.dto.ExamAttemptRequestDTO;
import htw.team1.studyPlanner.examAttempt.dto.ExamAttemptResponseDTO;
import htw.team1.studyPlanner.examAttempt.dto.ModuleExamOverviewDTO;
import htw.team1.studyPlanner.examAttempt.entity.ExamAttempt;
import htw.team1.studyPlanner.examAttempt.repository.ExamAttemptRepository;
import htw.team1.studyPlanner.exception.ConflictException;
import htw.team1.studyPlanner.exception.ResourceNotFoundException;
import htw.team1.studyPlanner.module.entity.StudyModule;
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
    public List<ModuleExamOverviewDTO> getExamAttemptsByModule() {
        List<ExamAttempt> allExamAttempts = examAttemptRepository
                .findByEnrollmentSemesterPlanUserIdOrderByEnrollmentIdAscAttemptNumberAsc(TEST_STUDENT_ID);
        if (allExamAttempts.isEmpty()) {
            return List.of();
        }

        Map<StudyModule, List<ExamAttempt>> groupedByModule = new LinkedHashMap<>();
        for (ExamAttempt examAttempt : allExamAttempts) {
            StudyModule module = examAttempt.getEnrollment().getModuleOffering().getModule();
            groupedByModule
                    .computeIfAbsent(module, k -> new ArrayList<>())
                    .add(examAttempt);
        }

        List<ModuleExamOverviewDTO> result = new ArrayList<>();
        for (Map.Entry<StudyModule, List<ExamAttempt>> entry : groupedByModule.entrySet()) {
            result.add(toModuleResponse(entry.getKey(), entry.getValue()));
        }
        return result;
    }



    // 3. POST
    public ExamAttemptResponseDTO createExamAttempt(Long semesterPlanId, Long enrollmentId, ExamAttemptRequestDTO request) {
        Enrollment enrollment = findEnrollmentOfStudent(semesterPlanId, enrollmentId);
        Long moduleId = enrollment.getModuleOffering().getModule().getId();
        List<ExamAttempt> existingAttempts = examAttemptRepository
                .findAllByUserIdAndModuleIdOrderBySemesterStartDateAsc(TEST_STUDENT_ID, moduleId);

        // Regel 1: Wurde das Modul schon bestanden, darf kein weiterer Versuch angelegt werden
        boolean alreadyPassed = containsPassedAttempt(existingAttempts);
        if (alreadyPassed) {
            throw new ConflictException("Modul ist bereits bestanden. Es kann kein weiterer Versuch angelegt werden.");
        }

        // Regel 2: Maximale Versuchszahl nicht ueberschreiten
        if (enrollment.getModuleOffering().getModule().isGradable() && existingAttempts.size() >= MAX_ATTEMPTS) {
            throw new ConflictException("Maximale Anzahl von " + MAX_ATTEMPTS + " Pruefungsversuchen erreicht.");
        }

        // Regel 3: Status aus Note und passed-Flag ableiten & gegen Modul-Benotung pruefen
        ExamStatus status = resolveAndValidateStatus(enrollment, request.grade(), request.passed());

        ExamAttempt attempt = new ExamAttempt();
        attempt.setEnrollment(enrollment);
        attempt.setAttemptNumber(existingAttempts.size() + 1);
        attempt.setGrade(request.grade());
        attempt.setStatus(status);

        ExamAttempt saved = examAttemptRepository.saveAndFlush(attempt);
        List<ExamAttempt> renumberedAttempts = renumberAttempts(moduleId);
        validateAttemptSequence(renumberedAttempts, saved.getId(), status);

        LOG.info("Pruefungsversuch {} (Versuch #{}) fuer Belegung {} angelegt",
                saved.getId(), saved.getAttemptNumber(), enrollmentId);

        return toAttemptResponse(saved);
    }

    // 4. PUT /exam-attempts/{id} - aktualisiert Note & Status eines bestehenden Versuchs
    public ExamAttemptResponseDTO updateExamAttempt(Long id, ExamAttemptRequestDTO request) {
        ExamAttempt attempt = findAttemptOfStudent(id);
        Enrollment enrollment = attempt.getEnrollment();

        ExamStatus newStatus = resolveAndValidateStatus(enrollment, request.grade(), request.passed());

        Long moduleId = enrollment.getModuleOffering().getModule().getId();
        List<ExamAttempt> attempts = examAttemptRepository
                .findAllByUserIdAndModuleIdOrderBySemesterStartDateAsc(TEST_STUDENT_ID, moduleId);
        validateAttemptSequence(attempts, id, newStatus);
        attempt.setGrade(request.grade());
        attempt.setStatus(newStatus);

        ExamAttempt saved = examAttemptRepository.save(attempt);
        LOG.info("Pruefungsversuch {} aktualisiert (Status: {})", saved.getId(), saved.getStatus());

        return toAttemptResponse(saved);
    }

    // 5. DELETE /exam-attempts/{id} - loescht Versuch und nummeriert verbleibende neu durch (1, 2, ...)
    public void deleteExamAttempt(Long id) {
        ExamAttempt attempt = findAttemptOfStudent(id);
        Long moduleId = attempt.getEnrollment().getModuleOffering().getModule().getId();

        examAttemptRepository.delete(attempt);
        examAttemptRepository.flush();

        List<ExamAttempt> remaining = renumberAttempts(moduleId);

        LOG.info("Pruefungsversuch {} geloescht und {} verbleibende Versuche neu nummeriert",
                id, remaining.size());
    }

    // Hat die Studentin dieses Modul bestanden? (egal in welcher Belegung)
    @Transactional(readOnly = true)
    public boolean isModulePassed(Long moduleId) {
        List<ExamAttempt> attempts = examAttemptRepository
                .findAllByUserIdAndModuleIdOrderBySemesterStartDateAsc(TEST_STUDENT_ID, moduleId);

        return containsPassedAttempt(attempts);
    }

    private List<ExamAttempt> renumberAttempts(Long moduleId) {
        List<ExamAttempt> attempts = examAttemptRepository
                .findAllByUserIdAndModuleIdOrderBySemesterStartDateAsc(TEST_STUDENT_ID, moduleId);

        int number = 1;
        for (ExamAttempt current : attempts) {
            if (current.getAttemptNumber() == null || current.getAttemptNumber() != number) {
                current.setAttemptNumber(number);
            }
            number++;
        }
        return examAttemptRepository.saveAll(attempts);
    }

    // --- Hilfsmethoden ---

    private Enrollment findEnrollmentOfStudent(Long semesterPlanId, Long enrollmentId) {
        Enrollment enrollment = enrollmentRepository.findByIdAndSemesterPlanId(enrollmentId, semesterPlanId)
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
        boolean isGradable = enrollment.getModuleOffering().getModule().isGradable();

        // Unbenotetes Modul: Note muss null sein
        if (!isGradable && grade != null) {
            throw new InvalidRequestException("Fuer unbenotete Module darf keine Note angegeben werden.");
        }

        // Fall A: Note wurde angegeben -> Status automatisch aus Note ableiten (<= 4.0 bestanden, > 4.0 nicht bestanden)
        if (grade != null) {
            Grade parsedGrade = Grade.fromValue(grade);
            boolean gradePassed = parsedGrade.isPassed();
            if (passed != null && passed != gradePassed) {
                throw new InvalidRequestException("Status 'passed' widerspricht der angegebenen Note.");
            }
            return gradePassed ? ExamStatus.BESTANDEN : ExamStatus.NICHT_BESTANDEN;
        }

        if (isGradable) {
            throw new InvalidRequestException("Fuer ein benotetes abgeschlossenes Modul muss eine Note angegeben werden.");
        }
        if (passed == null) {
            throw new InvalidRequestException("Bitte ein Ergebnis (passed) angeben");
        }
        return passed ? ExamStatus.BESTANDEN : ExamStatus.NICHT_BESTANDEN;
    }

    private void validateAttemptSequence(List<ExamAttempt> attempts, Long updatedAttemptId, ExamStatus updatedStatus) {
        for (int i = 0; i < attempts.size(); i++) {
            ExamAttempt current = attempts.get(i);
            ExamStatus effectiveStatus = current.getId().equals(updatedAttemptId)
                    ? updatedStatus
                    : current.getStatus();

            if (effectiveStatus == ExamStatus.BESTANDEN && i < attempts.size() - 1) {
                throw new InvalidRequestException(
                        "Ein bestandener Pruefungsversuch darf nicht vor weiteren Versuchen liegen.");
            }
        }
    }

    private ExamAttemptResponseDTO toAttemptResponse(ExamAttempt attempt) {
        Boolean passed = switch (attempt.getStatus()) {
            case BESTANDEN -> true;
            case NICHT_BESTANDEN -> false;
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

    private ModuleExamOverviewDTO toModuleResponse(StudyModule module, List<ExamAttempt> attempts) {
        attempts.sort(Comparator.comparingInt(ExamAttempt::getAttemptNumber));

        List<ExamAttemptResponseDTO> attemptDtos = attempts.stream()
                .map(this::toAttemptResponse)
                .toList();

        int usedAttempts = attempts.size();
        boolean isGradable = module.isGradable();
        Integer remainingAttempts = isGradable ? Math.max(0, MAX_ATTEMPTS - usedAttempts) : null;

        boolean passed = containsPassedAttempt(attempts);
        ModuleExamStatus moduleExamStatus;
        if (passed) {
            moduleExamStatus = ModuleExamStatus.BESTANDEN;
        } else if (isGradable && remainingAttempts == 0) {
            moduleExamStatus = ModuleExamStatus.ENDGUELTIG_NICHT_BESTANDEN;
        } else {
            moduleExamStatus = ModuleExamStatus.NOCH_NICHT_BESTANDEN;
        }

        boolean critical = isGradable && !passed && remainingAttempts == 1;

        return new ModuleExamOverviewDTO(
                module.getModuleNumber(),
                module.getName(),
                isGradable,
                usedAttempts,
                remainingAttempts,
                moduleExamStatus,
                critical,
                attemptDtos
        );
    }

    private static boolean containsPassedAttempt(List<ExamAttempt> attempts) {
        return attempts.stream()
                .anyMatch(a -> a.getStatus() == ExamStatus.BESTANDEN);
    }






}
