package htw.team1.studyPlanner.enrollment.service;

import htw.team1.studyPlanner.enrollment.dto.EnrollmentRequestDTO;
import htw.team1.studyPlanner.enrollment.dto.EnrollmentResponseDTO;
import htw.team1.studyPlanner.enrollment.dto.MoveEnrollmentRequestDTO;
import htw.team1.studyPlanner.enrollment.entity.Enrollment;
import htw.team1.studyPlanner.enrollment.repository.EnrollmentRepository;
import htw.team1.studyPlanner.enums.SemesterPlanType;
import htw.team1.studyPlanner.examAttempt.repository.ExamAttemptRepository;
import htw.team1.studyPlanner.exception.ConflictException;
import htw.team1.studyPlanner.exception.InvalidRequestException;
import htw.team1.studyPlanner.exception.ResourceNotFoundException;
import htw.team1.studyPlanner.module.entity.StudyModule;
import htw.team1.studyPlanner.module.repository.ModuleRepository;
import htw.team1.studyPlanner.moduleoffering.entity.ModuleOffering;
import htw.team1.studyPlanner.moduleoffering.service.ModuleOfferingService;
import htw.team1.studyPlanner.semesterplan.entity.SemesterPlan;
import htw.team1.studyPlanner.semesterplan.repository.SemesterPlanRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class EnrollmentService
{

    // Logger fuer Meldungen in der Konsole
    private final Logger LOG = LoggerFactory.getLogger(getClass());

    private final EnrollmentRepository enrollmentRepository;
    private final SemesterPlanRepository semesterPlanRepository;
    private final ModuleRepository moduleRepository;
    private final ModuleOfferingService moduleOfferingService;
    private final ExamAttemptRepository examAttemptRepository;

    public EnrollmentService(EnrollmentRepository enrollmentRepository,
                             SemesterPlanRepository semesterPlanRepository,
                             ModuleRepository moduleRepository,
                             ModuleOfferingService moduleOfferingService,
                             ExamAttemptRepository examAttemptRepository)
    {
        this.enrollmentRepository = enrollmentRepository;
        this.semesterPlanRepository = semesterPlanRepository;
        this.moduleRepository = moduleRepository;
        this.moduleOfferingService = moduleOfferingService;
        this.examAttemptRepository = examAttemptRepository;
    }

    //TODO: hat Keine ECTS/SWS-Validierung
    //Wenn ein Modul in einen Plan eingeplant wird, wird nicht geprueft, ob die ECTS- oder SWS-Grenze ueberschritten wird.
    // Die Entity hat targetEcts und targetWeeklyHours, aber diese werden nie geprueft.

    // Schreibt ein Modul in einen Semesterplan der eingeloggten Userin ein (legt eine Belegung an)
    public EnrollmentResponseDTO enrollToSemesterPlan(Long userId, Long semesterPlanId, EnrollmentRequestDTO request)
    {

        // 0. Request-Body mit moduleId vorhanden, sonst 400 Bad Request (wie beim Verschieben)
        if (request == null || request.moduleId() == null)
        {
            throw new InvalidRequestException("moduleId fehlt im Request-Body.");
        }

        // 1. Plan der Userin suchen, sonst 404 (auch bei Plaenen anderer Userinnen)
        SemesterPlan semesterPlan = findOwnPlanOrThrow(userId, semesterPlanId);

        // 1b. Plan gesperrt - einplanen nicht erlaubt, sonst 409
        if (semesterPlan.isLocked())
        {
            throw new ConflictException("Semesterplan " + semesterPlan.getSemester().getSemesterLabel()
                    + " ist gesperrt. Es können keine Module mehr eingeplant werden.");
        }

        // 1c. Urlaubssemester - einplanen nicht erlaubt, sonst 409
        if (semesterPlan.getSemesterPlanType() == SemesterPlanType.URLAUB)
        {
            throw new ConflictException(semesterPlan.getSemester().getSemesterLabel()
                    + " ist ein Urlaubssemester. Es können keine Module eingeplant werden.");
        }

        // 2. Modul suchen, sonst 404
        StudyModule module = moduleRepository.findById(request.moduleId())
                .orElseThrow(() -> new ResourceNotFoundException("Modul " + request.moduleId() + " nicht gefunden."));

        // 3. Modulangebot im Semester des Plans suchen, sonst 409
        ModuleOffering moduleOffering = moduleOfferingService.findModuleOfferingOrThrow(module, semesterPlan.getSemester());

        // 4. Schon im Plan? Dann 409
        if (enrollmentRepository.existsBySemesterPlanIdAndModuleOfferingId(semesterPlan.getId(), moduleOffering.getId()))
        {
            throw new ConflictException("Modul '" + module.getName() + "' ist im "
                    + semesterPlan.getSemester().getSemesterLabel() + " bereits eingeplant.");
        }

        // 5. Belegung anlegen und speichern
        Enrollment enrollment = new Enrollment();
        enrollment.setSemesterPlan(semesterPlan);
        enrollment.setModuleOffering(moduleOffering);
        Enrollment saved = enrollmentRepository.save(enrollment);

        // 6. Als Response-DTO zurueckgeben
        return toResponse(saved, false);
    }

    // VERSCHIEBEN einer Belegung vom aktuellen Semesterplan in einen anderen
    // Das Frontend schickt nur den Semesterplan, in den das Modul geschoben wird (Ziel)
    // das passende Modulangebot fuer dasselbe Modul im Zielsemester wird automatisch gesucht
    // (siehe enrollToSemesterPlan, Schritt 3).
    // Quell- und Zielplan muessen beide der eingeloggten Userin gehoeren, sonst 404.

    public EnrollmentResponseDTO moveEnrollment(Long userId, Long semesterPlanId, Long enrollmentId, MoveEnrollmentRequestDTO request)
    {
        // 1. Request - Body vorhanden, sonst 400 (bad request)
        if (request == null || request.targetSemesterPlanId() == null)
        {
            throw new InvalidRequestException("targetSemesterPlanId fehlt im Request-Body.");
        }

        // 2. Quellplan muss der Userin gehoeren, sonst 404 (not found)
        findOwnPlanOrThrow(userId, semesterPlanId);

        // 3. Belegung suchen, aber nur wenn sie zu diesem Semesterplan gehoert, sonst 404 (not found)
        Enrollment enrollment = enrollmentRepository.findByIdAndSemesterPlanId(enrollmentId, semesterPlanId)
                .orElseThrow(() -> new ResourceNotFoundException
                        ("Belegung " + enrollmentId + " in Semesterplan "
                                + semesterPlanId + " nicht gefunden."));
        // 3b. Pruefungsversuche vorhanden -> Verschieben nicht erlaubt, sonst 409 (conflict)
        if (examAttemptRepository.existsByEnrollmentId(enrollmentId)) {
            throw new ConflictException(
                    "Fuer dieses Modul sind bereits Pruefungsversuche eingetragen. Es kann nicht mehr verschoben werden.");
        }

        SemesterPlan sourcePlan = enrollment.getSemesterPlan();

        // 3c. Urspruenglicher Semesterplan gesperrt - Verschieben nicht erlaubt, sonst 409
        if (sourcePlan.isLocked())
        {
            throw new ConflictException("Semesterplan " + sourcePlan.getSemester().getSemesterLabel()
                    + " ist gesperrt. Module können daraus nicht mehr verschoben werden.");
        }

        // 4a. Ziel-Semesterplan suchen, er muss ebenfalls der Userin gehoeren, sonst 404 (not found)
        Long targetSemesterPlanId = request.targetSemesterPlanId();

        SemesterPlan targetPlan = semesterPlanRepository.findByIdAndUserId(targetSemesterPlanId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Der ausgewaehlte Semesterplan " + targetSemesterPlanId + " existiert nicht."));

        // 4b. Ziel-Semesterplan gesperrt -> Verschieben nicht erlaubt, sonst 409
        if (targetPlan.isLocked())
        {
            throw new ConflictException("Semesterplan " + targetPlan.getSemester().getSemesterLabel()
                    + " ist gesperrt. Es können keine Module mehr dorthin verschoben werden.");
        }

        // 4c. Ziel ist ein Urlaubssemester -> Verschieben nicht erlaubt, sonst 409
        if (targetPlan.getSemesterPlanType() == SemesterPlanType.URLAUB)
        {
            throw new ConflictException(targetPlan.getSemester().getSemesterLabel()
                    + " ist ein Urlaubssemester. Es können keine Module dorthin verschoben werden.");
        }

        // 5. Kein sinnvolles Verschieben
        if (targetPlan.getId().equals(sourcePlan.getId()))
            throw new InvalidRequestException("Die Semesterplaene sind identisch.");

        // 6. Modulangebot im Zielsemester suchen, sonst 409 (conflict)
        StudyModule module = enrollment.getModuleOffering().getModule();
        ModuleOffering targetOffering = moduleOfferingService.findModuleOfferingOrThrow(module, targetPlan.getSemester());

        // 7. Duplikat, dann 409 (conflict)
        if (enrollmentRepository.existsBySemesterPlanIdAndModuleOfferingId(targetPlan.getId(), targetOffering.getId()))
        {
            throw new ConflictException("Modul '" + module.getName() + "' ist im "
                    + targetPlan.getSemester().getSemesterLabel() + " bereits eingeplant.");
        }

        // 8. "Umhaengen"
        // Die bestehende Enrollment-Zeile in der Tabelle wird nicht gelöscht
        // und neu angelegt, sondern bekommt andere Fremdschlüssel von
        // Semesterplan (fk_semester_plan_id) und Modulangebot (fk_module_offering_id).
        enrollment.setSemesterPlan(targetPlan);
        enrollment.setModuleOffering(targetOffering);
        Enrollment saved = enrollmentRepository.save(enrollment);
        boolean hasExamAttempt = examAttemptRepository.existsByEnrollmentId(saved.getId());
        return toResponse(saved, hasExamAttempt);

    }

    // Wandelt eine Belegung in das Response-DTO um (wird auch von SemesterPlanService genutzt)
    public static EnrollmentResponseDTO toResponse(Enrollment enrollment, boolean hasExamAttempt)
    {
        StudyModule module = enrollment.getModuleOffering().getModule();
        return new EnrollmentResponseDTO(
                enrollment.getId(),
                enrollment.getSemesterPlan().getId(),
                enrollment.getModuleOffering().getId(),
                module.getId(),
                module.getName(),
                module.getEcts(),
                module.getWeeklyHours(),
                hasExamAttempt
        );
    }

    // Belegung loeschen (nur aus einem Plan der eingeloggten Userin)
    public void deleteEnrollment(Long userId, Long semesterPlanId, Long enrollmentId)
    {
        findOwnPlanOrThrow(userId, semesterPlanId);

        Enrollment enrollment = enrollmentRepository.findByIdAndSemesterPlanId(enrollmentId, semesterPlanId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Belegung " + enrollmentId + " in Semesterplan " + semesterPlanId + " nicht gefunden."));
        if (examAttemptRepository.existsByEnrollmentId(enrollmentId)) {
            throw new ConflictException("Belegung kann nicht geloescht werden, da bereits Pruefungsversuche existieren.");
        }

        if (enrollment.getSemesterPlan().isLocked()) {
            throw new ConflictException("Semesterplan " + enrollment.getSemesterPlan().getSemester().getSemesterLabel()
                    + " ist gesperrt. Module koennen daraus nicht mehr entfernt werden.");
        }

        enrollmentRepository.delete(enrollment);

        LOG.info("Belegung {} aus Semesterplan {} geloescht", enrollmentId, semesterPlanId);
    }

    // Plan der Userin laden. Plaene anderer Userinnen werden wie nicht vorhandene behandelt (404),
    // damit man nicht herausfinden kann, ob eine fremde Plan-ID existiert.
    private SemesterPlan findOwnPlanOrThrow(Long userId, Long semesterPlanId)
    {
        return semesterPlanRepository.findByIdAndUserId(semesterPlanId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Semesterplan " + semesterPlanId + " nicht gefunden."));
    }
}
