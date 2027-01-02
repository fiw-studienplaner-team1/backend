package htw.team1.studyPlanner.semesterplan.service;

import htw.team1.studyPlanner.enrollment.dto.ClearEnrollmentsResponseDTO;
import htw.team1.studyPlanner.enrollment.dto.EnrollmentResponseDTO;
import htw.team1.studyPlanner.enrollment.entity.Enrollment;
import htw.team1.studyPlanner.enrollment.repository.EnrollmentRepository;
import htw.team1.studyPlanner.enrollment.service.EnrollmentService;
import htw.team1.studyPlanner.enums.SemesterPlanType;
import htw.team1.studyPlanner.examAttempt.repository.ExamAttemptRepository;
import htw.team1.studyPlanner.exception.ConflictException;
import htw.team1.studyPlanner.exception.InvalidRequestException;
import htw.team1.studyPlanner.exception.ResourceNotFoundException;
import htw.team1.studyPlanner.moduleoffering.service.ModuleOfferingService;
import htw.team1.studyPlanner.semester.entity.Semester;
import htw.team1.studyPlanner.semester.repository.SemesterRepository;
import htw.team1.studyPlanner.semester.service.SemesterService;
import htw.team1.studyPlanner.semesterplan.dto.LockSemesterPlanRequestDTO;
import htw.team1.studyPlanner.semesterplan.dto.SemesterPlanRequestDTO;
import htw.team1.studyPlanner.semesterplan.dto.SemesterPlanResponseDTO;
import htw.team1.studyPlanner.semesterplan.dto.SemesterPlanTargetEctsRequestDTO;
import htw.team1.studyPlanner.semesterplan.dto.SemesterPlanTypeRequestDTO;
import htw.team1.studyPlanner.semesterplan.entity.SemesterPlan;
import htw.team1.studyPlanner.semesterplan.repository.SemesterPlanRepository;
import htw.team1.studyPlanner.student.entity.Student;
import htw.team1.studyPlanner.student.service.StudentService;
import htw.team1.studyPlanner.user.entity.User;
import htw.team1.studyPlanner.user.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class SemesterPlanService
{
    // Logger fuer Meldungen in der Konsole
    private final Logger LOG = LoggerFactory.getLogger(getClass());

    private final SemesterPlanRepository semesterPlanRepository;
    private final SemesterRepository semesterRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final SemesterService semesterService;
    private final ModuleOfferingService moduleOfferingService;
    private final ExamAttemptRepository examAttemptRepository;
    private final StudentService studentService;

    public SemesterPlanService(SemesterPlanRepository semesterPlanRepository,
                               SemesterRepository semesterRepository,
                               EnrollmentRepository enrollmentRepository,
                               UserRepository userRepository,
                               SemesterService semesterService,
                               ModuleOfferingService moduleOfferingService,
                               ExamAttemptRepository examAttemptRepository,
                               StudentService studentService)
    {
        this.semesterPlanRepository = semesterPlanRepository;
        this.semesterRepository = semesterRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.userRepository = userRepository;
        this.semesterService = semesterService;
        this.moduleOfferingService = moduleOfferingService;
        this.examAttemptRepository = examAttemptRepository;
        this.studentService = studentService;
    }

    // Startplaene: legt ab dem Startsemester der Studentin alle Semesterplaene an,
    // mindestens die Regelstudienzeit, bei laengerem Studium bis zum aktuellen Semester.
    // Das Frontend ruft das einmal auf, wenn die Studentin noch keine Plaene hat.
    // Mehrfach aufrufbar: Vorhandene Plaene werden uebersprungen, nichts entsteht doppelt.
    // Entweder alle neuen Plaene werden gespeichert oder keiner: saveAll laeuft in einer Transaktion.
    // Bewusst kein @Transactional an der Methode: getOrCreate und ensureOfferings fangen Unique-Fehler
    // bei gleichzeitigen Anfragen ab und machen weiter. In einer gemeinsamen Transaktion geht das nicht,
    // weil PostgreSQL sie nach dem ersten Fehler abbricht (500 statt 409).
    public List<SemesterPlanResponseDTO> createStartPlans(Long userId)
    {
        // 1. Studierendenprofil laden, ohne Profil 404 (kein Startsemester bekannt)
        Student student = studentService.getStudent(userId);
        int numberOfPlans = studentService.numberOfStartPlans(student);
        User user = userRepository.getReferenceById(userId);

        // 2. Ab dem Startsemester Semester fuer Semester durchgehen
        Semester semester = student.getMatriculationSemester();
        List<SemesterPlan> newPlans = new ArrayList<>();
        for (int i = 0; i < numberOfPlans; i++)
        {
            // Plan schon vorhanden (z. B. zweiter Tab)? Dann ueberspringen.
            if (!semesterPlanRepository.existsByUserIdAndSemesterId(userId, semester.getId()))
            {
                // Auch vergangene Semester brauchen Modulangebote, sonst ist dort jedes Modul "nicht angeboten"
                moduleOfferingService.ensureOfferings(semester);

                SemesterPlan semesterPlan = new SemesterPlan();
                semesterPlan.setUser(user);
                semesterPlan.setSemester(semester);
                newPlans.add(semesterPlan);
            }

            // Naechstes Semester nur holen, wenn noch eins gebraucht wird (sonst entsteht eins zu viel)
            if (i < numberOfPlans - 1)
            {
                semester = semesterService.getOrCreateFollowingSemester(semester);
            }
        }
        // 3. Alle neuen Plaene zusammen speichern. Hat eine gleichzeitige Anfrage (zweiter Tab) sie schon
        //    angelegt, greift der Unique-Constraint an SemesterPlan -> 409 (GlobalExceptionHandler).
        semesterPlanRepository.saveAll(newPlans);
        LOG.info("Startplaene: {} von {} Semesterplaenen neu angelegt (ab {})",
                newPlans.size(), numberOfPlans, student.getMatriculationSemester().getSemesterLabel());

        // 4. Alle Plaene zurueckgeben, wie beim GET
        return getSemesterPlans(userId);
    }

    // Legt fuer die Studentin einen leeren Semesterplan an ("Semester hinzufuegen").
    // Welches Semester, entscheidet findSemesterForNewPlan (mit oder ohne semesterId).
    // TODO: Obergrenze fuer die Anzahl Semester pruefen (eigener Task)
    public SemesterPlanResponseDTO createSemesterPlan(Long userId, SemesterPlanRequestDTO request)
    {
        // 1. Semester bestimmen (404, wenn eine unbekannte semesterId geschickt wurde)
        Semester semester = findSemesterForNewPlan(userId, request);

        // 2. Gibt es schon einen Plan in diesem Semester? Dann 409 Conflict.
        //    Kommen zwei Anfragen gleichzeitig (Doppelklick), faengt der Unique-Constraint an
        //    SemesterPlan den zweiten ab -> ebenfalls 409 (GlobalExceptionHandler).
        if (semesterPlanRepository.existsByUserIdAndSemesterId(userId, semester.getId()))
        {
            throw new ConflictException("Fuer " + semester.getSemesterLabel() + " gibt es bereits einen Semesterplan.");
        }

        // 3. Fehlende Modulangebote fuer das Semester anlegen. Notfall-Weg: Die Startvorbereitung
        //    deckt nur 6 Semester ab; ohne Angebote waere im neuen Semester jedes Modul "nicht angeboten".
        moduleOfferingService.ensureOfferings(semester);

        // 4. Neuen Plan anlegen und speichern
        SemesterPlan semesterPlan = new SemesterPlan();
        User user = userRepository.getReferenceById(userId);
        semesterPlan.setUser(user);
        semesterPlan.setSemester(semester);
        SemesterPlan saved = semesterPlanRepository.save(semesterPlan);
        LOG.info("Semesterplan {} fuer {} angelegt", saved.getId(), semester.getSemesterLabel());

        // 5. Als Response-DTO zurueckgeben (neuer Plan, noch keine Belegungen)
        return toResponse(saved, List.of(), generalTargetEcts(userId));
    }

    // In welchem Semester wird der neue Plan angelegt?
    // - mit semesterId:  genau dieses Semester (z. B. eine Luecke wieder fuellen), sonst 404;
    //                    vor dem Startsemester der Studentin 400
    // - ohne semesterId: das Semester nach dem letzten Plan der Studentin
    // - noch kein Plan:  das Startsemester der Studentin; Konten ohne Studierendenprofil
    //                    (Lehrende, Admins) haben keins und bekommen das aktuelle Semester
    // TODO: Bestandene Module kommen in einem eigenen Task dazu
    private Semester findSemesterForNewPlan(Long userId, SemesterPlanRequestDTO request)
    {
        if (request != null && request.semesterId() != null)
        {
            Semester semester = semesterRepository.findById(request.semesterId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Semester " + request.semesterId() + " nicht gefunden."));

            // Nicht vor dem Studienbeginn: Mit Studierendenprofil ist das Startsemester das frueheste
            // erlaubte Semester -> sonst 400. Konten ohne Profil (Lehrende, Admins) haben kein
            // Startsemester, dort wird nicht geprueft.
            Optional<Student> student = studentService.findByUserId(userId);
            if (student.isPresent()
                    && semester.getStartDate().isBefore(student.get().getMatriculationSemester().getStartDate()))
            {
                throw new InvalidRequestException("Vor deinem Studienbeginn koennen keine Semester angelegt werden.");
            }
            return semester;
        }

        return semesterPlanRepository.findFirstByUserIdOrderBySemesterStartDateDesc(userId)
                .map(lastPlan -> semesterService.getOrCreateFollowingSemester(lastPlan.getSemester()))
                .orElseGet(() -> studentService.findByUserId(userId)
                        .map(Student::getMatriculationSemester)
                        .orElseGet(semesterService::getOrCreateCurrentSemester));
    }

    // Laedt alle Semesterplaene der Studentin mit ihren eingeplanten Modulen.
    // Fehlende Semester zwischen erstem und letztem Plan (z. B. nach dem Entfernen eines mittleren
    // Plans) kommen als Luecke mit id null, damit das Frontend sie anzeigen und wieder fuellen kann.
    public List<SemesterPlanResponseDTO> getSemesterPlans(Long userId)
    {

        // 1. Alle Plaene der Studentin, sortiert nach Semester (1. Abfrage)
        List<SemesterPlan> semesterPlans = semesterPlanRepository.findByUserIdOrderBySemesterStartDateAsc(userId);

        // 2. Keine Plaene? Dann leere Liste statt Fehler
        if (semesterPlans.isEmpty())
        {
            return List.of();
        }

        // 3. Alle Belegungen dieser Plaene auf einmal laden (2. Abfrage, gegen N+1)
        List<Enrollment> allEnrollments = enrollmentRepository.findBySemesterPlanIn(semesterPlans);

        // Welche dieser Belegungen haben schon einen Pruefungsversuch? Auch in einer Abfrage (3.),
        // damit das Frontend ("Plan leeren"-Button) pro Belegung weiss, ob sie entfernbar
        // waere, ohne clearEnrollments() testweise aufzurufen.
        List<Long> planIds = semesterPlans.stream().map(SemesterPlan::getId).toList();
        Set<Long> enrollmentIdsWithAttempts = examAttemptRepository.findByEnrollmentSemesterPlanIdIn(planIds).stream()
                .map(attempt -> attempt.getEnrollment().getId())
                .collect(Collectors.toSet());

        // 4. Alle Semester vom ersten bis zum letzten Plan laden (4. Abfrage).
        //    Der GET legt dabei nichts an, er liest nur vorhandene Semester.
        Semester firstSemester = semesterPlans.getFirst().getSemester();
        Semester lastSemester = semesterPlans.getLast().getSemester();
        List<Semester> semestersInRange = semesterService.findSemestersFromTo(firstSemester, lastSemester);

        // 5. Pro Semester: vorhandener Plan mit seinen Belegungen, sonst eine Luecke
        Map<Long, SemesterPlan> planBySemesterId = semesterPlans.stream()
                .collect(Collectors.toMap(plan -> plan.getSemester().getId(), Function.identity()));

        // Allgemeines ECTS-Ziel, gilt fuer alle Plaene ohne eigenes Ziel und fuer Luecken
        int generalTargetEcts = generalTargetEcts(userId);

        List<SemesterPlanResponseDTO> result = new ArrayList<>();
        for (Semester semester : semestersInRange)
        {
            SemesterPlan semesterPlan = planBySemesterId.get(semester.getId());
            if (semesterPlan == null)
            {
                result.add(toGapResponse(semester, generalTargetEcts));
            } else
            {
                result.add(toResponse(semesterPlan, findEnrollmentsOfSemesterPlan(semesterPlan, allEnrollments, enrollmentIdsWithAttempts), generalTargetEcts));
            }
        }
        return result;
    }

    // Entfernt einen leeren Semesterplan der Studentin (letzter oder mittlerer).
    // Ein entfernter mittlerer Plan erscheint im GET danach als Luecke.
    public void deleteSemesterPlan(Long userId, Long semesterPlanId)
    {
        // 1. Plan der Studentin suchen, sonst 404 Not Found (auch bei Plaenen anderer Studentinnen)
        SemesterPlan semesterPlan = semesterPlanRepository.findByIdAndUserId(semesterPlanId, userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Semesterplan " + semesterPlanId + " nicht gefunden."));

        //2. Plan gesperrt - Loeschen nicht erlaubt, auch wenn er leer ist (Trash-Icon ist dafuer deaktiviert).
        if (semesterPlan.isLocked())
        {
            throw new ConflictException("Semesterplan " + semesterPlan.getSemester().getSemesterLabel()
                    + " ist gesperrt und kann nicht entfernt werden.");
        }

        // 3. Enthaelt der Plan noch Module? Dann 409 Conflict
        String label = semesterPlan.getSemester().getSemesterLabel();
        if (enrollmentRepository.existsBySemesterPlanId(semesterPlanId))
        {
            throw new ConflictException("Semesterplan " + label
                    + " enthaelt noch Module. Bitte zuerst entfernen oder verschieben.");
        }

        // 4. Loeschen. Wird genau zwischen Pruefung und Loeschen ein Modul eingeplant, greift der
        //    Fremdschluessel der Belegung -> ebenfalls 409 (GlobalExceptionHandler), kein 500.
        semesterPlanRepository.delete(semesterPlan);
        LOG.info("Semesterplan {} ({}) entfernt", semesterPlanId, label);
    }

    // Sperrt oder entsperrt einen Semesterplan der Studentin.
    public SemesterPlanResponseDTO setLocked(Long userId, Long semesterPlanId, LockSemesterPlanRequestDTO request)
    {
        // 1. Body mit locked vorhanden, sonst 400 Bad Request
        if (request == null || request.locked() == null)
        {
            throw new InvalidRequestException("locked fehlt im Request-Body.");
        }

        // 2. Plan der Studentin suchen, sonst 404 Not Found
        SemesterPlan semesterPlan = semesterPlanRepository.findByIdAndUserId(semesterPlanId, userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Semesterplan " + semesterPlanId + " nicht gefunden."));

        // 3. Sperrstatus setzen und speichern
        semesterPlan.setLocked(request.locked());
        SemesterPlan saved = semesterPlanRepository.save(semesterPlan);
        LOG.info("Semesterplan {} ({}): locked = {}", semesterPlanId,
                saved.getSemester().getSemesterLabel(), saved.isLocked());

        // 4. Als Response-DTO zurueckgeben, inkl. seiner aktuellen Belegungen
        return toResponseWithEnrollments(saved);
    }

    // Sperrt oder entsperrt alle Semesterplaene der Studentin auf einmal.
    // Entweder aendern sich alle oder keiner: saveAll laeuft in einer Transaktion.
    public List<SemesterPlanResponseDTO> setAllLocked(Long userId, LockSemesterPlanRequestDTO request)
    {
        // 1. Body mit locked vorhanden, sonst 400 Bad Request
        if (request == null || request.locked() == null)
        {
            throw new InvalidRequestException("locked fehlt im Request-Body.");
        }

        // 2. Sperrstatus bei allen Plaenen setzen und zusammen speichern
        List<SemesterPlan> semesterPlans = semesterPlanRepository.findByUserIdOrderBySemesterStartDateAsc(userId);
        semesterPlans.forEach(semesterPlan -> semesterPlan.setLocked(request.locked()));
        semesterPlanRepository.saveAll(semesterPlans);
        LOG.info("{} Semesterplaene: locked = {}", semesterPlans.size(), request.locked());

        // 3. Alle Plaene zurueckgeben, wie beim GET
        return getSemesterPlans(userId);
    }

    // Kennzeichnet einen Semesterplan der Studentin als regulaeres, Urlaubs- oder Auslandssemester.
    public SemesterPlanResponseDTO setSemesterPlanType(Long userId, Long semesterPlanId, SemesterPlanTypeRequestDTO request)
    {
        // 1. Body mit semesterPlanType vorhanden, sonst 400 Bad Request
        if (request == null || request.semesterPlanType() == null)
        {
            throw new InvalidRequestException("semesterPlanType fehlt im Request-Body.");
        }

        // 2. Plan der Studentin suchen, sonst 404 Not Found (auch bei Plaenen anderer Studentinnen)
        SemesterPlan semesterPlan = semesterPlanRepository.findByIdAndUserId(semesterPlanId, userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Semesterplan " + semesterPlanId + " nicht gefunden."));
        String label = semesterPlan.getSemester().getSemesterLabel();

        // 3. Plan gesperrt - Kennzeichnen nicht erlaubt, sonst 409 Conflict
        if (semesterPlan.isLocked())
        {
            throw new ConflictException("Semesterplan " + label + " ist gesperrt und kann nicht gekennzeichnet werden.");
        }

        // 4. Im Urlaubssemester sind keine Module erlaubt. Enthaelt der Plan noch welche, dann 409 Conflict
        if (request.semesterPlanType() == SemesterPlanType.URLAUB
                && enrollmentRepository.existsBySemesterPlanId(semesterPlanId))
        {
            throw new ConflictException("Semesterplan " + label + " enthaelt noch Module und kann kein Urlaubssemester"
                    + " werden. Bitte zuerst entfernen oder verschieben.");
        }

        // 5. Typ setzen und speichern
        semesterPlan.setSemesterPlanType(request.semesterPlanType());
        SemesterPlan saved = semesterPlanRepository.save(semesterPlan);
        LOG.info("Semesterplan {} ({}): semesterPlanType = {}", semesterPlanId, label, saved.getSemesterPlanType());

        // 6. Als Response-DTO zurueckgeben, inkl. seiner aktuellen Belegungen
        return toResponseWithEnrollments(saved);
    }

    // Setzt das eigene ECTS-Ziel eines Semesterplans. null setzt es zurueck, dann gilt das allgemeine Ziel.
    // Bewusst auch bei gesperrten Plaenen erlaubt: Die Sperre schuetzt die Module, nicht das Ziel.
    public SemesterPlanResponseDTO setTargetEcts(Long userId, Long semesterPlanId, SemesterPlanTargetEctsRequestDTO request)
    {
        // 1. Body vorhanden und Wert null oder 0 bis 50, sonst 400 Bad Request
        if (request == null)
        {
            throw new InvalidRequestException("Request-Body fehlt.");
        }
        Integer targetEcts = request.targetEcts();
        if (targetEcts != null && (targetEcts < 0 || targetEcts > 50))
        {
            throw new InvalidRequestException("targetEcts muss zwischen 0 und 50 liegen.");
        }

        // 2. Plan der Studentin suchen, sonst 404 Not Found (auch bei Plaenen anderer Studentinnen)
        SemesterPlan semesterPlan = semesterPlanRepository.findByIdAndUserId(semesterPlanId, userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Semesterplan " + semesterPlanId + " nicht gefunden."));

        // 3. ECTS-Ziel setzen und speichern
        semesterPlan.setTargetEcts(targetEcts);
        SemesterPlan saved = semesterPlanRepository.save(semesterPlan);

        // 4. Als Response-DTO zurueckgeben, inkl. seiner aktuellen Belegungen
        return toResponseWithEnrollments(saved);
    }

    // "Plan leeren" - entfernt in allen ungesperrten Plaenen der Studentin
    // alle Belegungen, fuer die noch kein Pruefungsversuch eingetragen ist. Gesperrte Plaene bleiben
    // unangetastet, geleerte Plaene bleiben als leere Plaene bestehen (werden nicht geloescht).
    public ClearEnrollmentsResponseDTO clearEnrollments(Long userId)
    {
        // 1. Alle ungesperrten Plaene der Studentin (1. Abfrage)
        List<SemesterPlan> unlockedPlans = semesterPlanRepository.findByUserIdAndLockedFalse(userId);
        if (unlockedPlans.isEmpty())
        {
            return new ClearEnrollmentsResponseDTO(0);
        }

        // 2. Alle Belegungen dieser Plaene auf einmal laden (2. Abfrage, gegen N+1)
        List<Enrollment> enrollments = enrollmentRepository.findBySemesterPlanIn(unlockedPlans);
        if (enrollments.isEmpty())
        {
            return new ClearEnrollmentsResponseDTO(0);
        }

        // 3. Welche dieser Belegungen haben schon Pruefungsversuche? Auch in einer Abfrage (3.),
        //    die Belegungs-Ids werden aus den geladenen Pruefungsversuchen herausgezogen.
        List<Long> planIds = unlockedPlans.stream().map(SemesterPlan::getId).toList();
        Set<Long> enrollmentIdsWithAttempts = examAttemptRepository.findByEnrollmentSemesterPlanIdIn(planIds).stream()
                .map(attempt -> attempt.getEnrollment().getId())
                .collect(Collectors.toSet());

        // 4. Nur die Belegungen ohne Pruefungsversuch entfernen
        List<Enrollment> toRemove = enrollments.stream()
                .filter(enrollment -> !enrollmentIdsWithAttempts.contains(enrollment.getId()))
                .toList();

        enrollmentRepository.deleteAll(toRemove);
        LOG.info("Plan leeren: {} Belegungen aus {} ungesperrten Semesterplaenen entfernt",
                toRemove.size(), unlockedPlans.size());

        return new ClearEnrollmentsResponseDTO(toRemove.size());
    }

    // Sucht aus allen geladenen Belegungen die des einen Plans heraus und wandelt sie in DTOs um
    private static List<EnrollmentResponseDTO> findEnrollmentsOfSemesterPlan(SemesterPlan semesterPlan,
                                                                             List<Enrollment> allEnrollments,
                                                                             Set<Long> enrollmentIdsWithAttempts)
    {
        List<EnrollmentResponseDTO> enrollmentsOfPlan = new ArrayList<>();
        for (Enrollment enrollment : allEnrollments)
        {
            if (enrollment.getSemesterPlan().getId().equals(semesterPlan.getId()))
            {
                boolean hasExamAttempt = enrollmentIdsWithAttempts.contains(enrollment.getId());
                enrollmentsOfPlan.add(EnrollmentService.toResponse(enrollment, hasExamAttempt));
            }
        }
        return enrollmentsOfPlan;
    }

    // Luecke: Semester ohne Plan zwischen erstem und letztem Plan. id ist null, weil es keinen Plan gibt;
    // ueber semesterId kann das Frontend die Luecke per POST /semesterplans wieder fuellen.
    private static SemesterPlanResponseDTO toGapResponse(Semester semester, int generalTargetEcts)
    {
        return new SemesterPlanResponseDTO(null, semester.getId(), semester.getSemesterLabel(), List.of(), false,
                SemesterPlanType.REGULAER, null, generalTargetEcts);
    }

    // Laedt die Belegungen eines einzelnen Plans und wandelt ihn damit in das Response-DTO um.
    // Nur fuer einen Plan gedacht; getSemesterPlans laedt die Belegungen aller Plaene auf einmal (gegen N+1).
    private SemesterPlanResponseDTO toResponseWithEnrollments(SemesterPlan semesterPlan)
    {
        List<Enrollment> enrollments = enrollmentRepository.findBySemesterPlanId(semesterPlan.getId());

        // Welche dieser Belegungen haben schon einen Pruefungsversuch?
        Set<Long> enrollmentIdsWithAttempts = examAttemptRepository
                .findByEnrollmentSemesterPlanIdIn(List.of(semesterPlan.getId())).stream()
                .map(attempt -> attempt.getEnrollment().getId())
                .collect(Collectors.toSet());

        List<EnrollmentResponseDTO> enrollmentDtos = enrollments.stream()
                .map(enrollment -> EnrollmentService.toResponse(enrollment,
                        enrollmentIdsWithAttempts.contains(enrollment.getId())))
                .toList();
        return toResponse(semesterPlan, enrollmentDtos, generalTargetEcts(semesterPlan.getUser().getId()));
    }

    // Wandelt die Entity in das Response-DTO um (POST: Belegungen leer, GET: mit Belegungen)
    private static SemesterPlanResponseDTO toResponse(SemesterPlan semesterPlan, List<EnrollmentResponseDTO> enrollments,
                                                      int generalTargetEcts)
    {
        Integer ownTargetEcts = semesterPlan.getTargetEcts();
        return new SemesterPlanResponseDTO(
                semesterPlan.getId(),
                semesterPlan.getSemester().getId(),
                semesterPlan.getSemester().getSemesterLabel(),
                enrollments,
                semesterPlan.isLocked(),
                semesterPlan.getSemesterPlanType(),
                ownTargetEcts,
                ownTargetEcts != null ? ownTargetEcts : generalTargetEcts
        );
    }

    // Allgemeines ECTS-Ziel des Kontos
    private int generalTargetEcts(Long userId)
    {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Konto nicht gefunden."))
                .getTargetEcts();
    }
}
