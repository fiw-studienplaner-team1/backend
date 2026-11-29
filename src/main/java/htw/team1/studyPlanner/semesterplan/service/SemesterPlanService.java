package htw.team1.studyPlanner.semesterplan.service;

import htw.team1.studyPlanner.semesterplan.dto.SemesterPlanFilledResponseDTO;
import htw.team1.studyPlanner.semesterplan.dto.SemesterPlanEmptyRequestDTO;
import htw.team1.studyPlanner.semesterplan.dto.SemesterPlanCreateResponseDTO;
import htw.team1.studyPlanner.semesterplan.entity.SemesterPlan;
import htw.team1.studyPlanner.semesterplan.repository.SemesterPlanRepository;
import htw.team1.studyPlanner.semester.entity.Semester;
import htw.team1.studyPlanner.semester.repository.SemesterRepository;
import htw.team1.studyPlanner.user.entity.User;
import htw.team1.studyPlanner.user.repository.UserRepository;
import htw.team1.studyPlanner.enums.Cycle;
import htw.team1.studyPlanner.enrollment.dto.EnrollmentResponseDTO;
import htw.team1.studyPlanner.enrollment.entity.Enrollment;
import htw.team1.studyPlanner.enrollment.repository.EnrollmentRepository;
import htw.team1.studyPlanner.enrollment.service.EnrollmentService;
import htw.team1.studyPlanner.exception.ConflictException;
import htw.team1.studyPlanner.exception.ResourceNotFoundException;
import htw.team1.studyPlanner.moduleoffering.service.ModuleOfferingService;
import htw.team1.studyPlanner.semester.entity.Semester;
import htw.team1.studyPlanner.semester.repository.SemesterRepository;
import htw.team1.studyPlanner.semester.service.SemesterService;
import htw.team1.studyPlanner.semesterplan.dto.SemesterPlanRequestDTO;
import htw.team1.studyPlanner.semesterplan.dto.SemesterPlanResponseDTO;
import htw.team1.studyPlanner.semesterplan.entity.SemesterPlan;
import htw.team1.studyPlanner.semesterplan.repository.SemesterPlanRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class SemesterPlanService
{

    // TODO: Durch die eingeloggte Studentin ersetzen, sobald der Login fertig ist
    private static final Long TEST_STUDENT_ID = 1L;

    // Logger fuer Meldungen in der Konsole
    private final Logger LOG = LoggerFactory.getLogger(getClass());

    private final SemesterPlanRepository semesterPlanRepository;
    private final SemesterRepository semesterRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final SemesterService semesterService;
    private final ModuleOfferingService moduleOfferingService;

    public SemesterPlanService(SemesterPlanRepository semesterPlanRepository,
                               SemesterRepository semesterRepository,
                               EnrollmentRepository enrollmentRepository,
                               UserRepository userRepository,
                               SemesterService semesterService,
                               ModuleOfferingService moduleOfferingService)
    {
        this.semesterPlanRepository = semesterPlanRepository;
        this.semesterRepository = semesterRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.userRepository = userRepository;
        this.semesterService = semesterService;
        this.moduleOfferingService = moduleOfferingService;
    }

    // Legt fuer die Test-Studentin einen leeren Semesterplan an ("Semester hinzufuegen").
    // Welches Semester, entscheidet findSemesterForNewPlan (mit oder ohne semesterId).
    // TODO: Obergrenze fuer die Anzahl Semester pruefen (eigener Task)
    public SemesterPlanResponseDTO createSemesterPlan(SemesterPlanRequestDTO request)
    {
        // 1. Semester bestimmen (404, wenn eine unbekannte semesterId geschickt wurde)
        Semester semester = findSemesterForNewPlan(request);

        // 2. Gibt es schon einen Plan in diesem Semester? Dann 409 Conflict.
        //    Kommen zwei Anfragen gleichzeitig (Doppelklick), faengt der Unique-Constraint an
        //    SemesterPlan den zweiten ab -> ebenfalls 409 (GlobalExceptionHandler).
        if (semesterPlanRepository.existsByUserIdAndSemesterId(TEST_STUDENT_ID, semester.getId()))
        {
            throw new ConflictException("Fuer " + semester.getSemesterLabel() + " gibt es bereits einen Semesterplan.");
        }

        // 3. Fehlende Modulangebote fuer das Semester anlegen. Notfall-Weg: Die Startvorbereitung
        //    deckt nur 6 Semester ab; ohne Angebote waere im neuen Semester jedes Modul "nicht angeboten".
        moduleOfferingService.ensureOfferings(semester);

        // 4. Neuen Plan anlegen und speichern
        SemesterPlan semesterPlan = new SemesterPlan();
        semesterPlan.setUser(user);
        semesterPlan.setSemester(semester);
        SemesterPlan saved = semesterPlanRepository.save(semesterPlan);
        LOG.info("Semesterplan {} fuer {} angelegt", saved.getId(), semester.getSemesterLabel());

        // 5. Als Response-DTO zurueckgeben (neuer Plan, noch keine Belegungen)
        return toResponse(saved, List.of());
    }

    // In welchem Semester wird der neue Plan angelegt?
    // - mit semesterId:  genau dieses Semester (z. B. eine Luecke wieder fuellen), sonst 404
    // - ohne semesterId: das Semester nach dem letzten Plan der Studentin
    // - noch kein Plan:  das aktuelle Semester (erstes Semester ist immer das aktuelle)
    // TODO: Vergangene Semester und bestandene Module kommen in eigenen Tasks dazu
    private Semester findSemesterForNewPlan(SemesterPlanRequestDTO request)
    {
        if (request != null && request.semesterId() != null)
        {
            return semesterRepository.findById(request.semesterId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Semester " + request.semesterId() + " nicht gefunden."));
        }

        return semesterPlanRepository.findFirstByUserIdOrderBySemesterStartDateDesc(TEST_STUDENT_ID)
                .map(lastPlan -> semesterService.getOrCreateFollowingSemester(lastPlan.getSemester()))
                .orElseGet(semesterService::getOrCreateCurrentSemester);
    }

    // Laedt alle Semesterplaene der Test-Studentin mit ihren eingeplanten Modulen.
    // Fehlende Semester zwischen erstem und letztem Plan (z. B. nach dem Entfernen eines mittleren
    // Plans) kommen als Luecke mit id null, damit das Frontend sie anzeigen und wieder fuellen kann.
    public List<SemesterPlanResponseDTO> getSemesterPlans()
    {

        // 1. Alle Plaene der Studentin, sortiert nach Semester (1. Abfrage)
        List<SemesterPlan> semesterPlans = semesterPlanRepository.findByUserIdOrderBySemesterStartDateAsc(TEST_STUDENT_ID);

        // 2. Keine Plaene? Dann leere Liste statt Fehler
        if (semesterPlans.isEmpty())
        {
            return List.of();
        }

        // 3. Alle Belegungen dieser Plaene auf einmal laden (2. Abfrage, gegen N+1)
        List<Enrollment> allEnrollments = enrollmentRepository.findBySemesterPlanIn(semesterPlans);

        // 4. Alle Semester vom ersten bis zum letzten Plan laden (3. Abfrage).
        //    Der GET legt dabei nichts an, er liest nur vorhandene Semester.
        Semester firstSemester = semesterPlans.get(0).getSemester();
        Semester lastSemester = semesterPlans.get(semesterPlans.size() - 1).getSemester();
        List<Semester> semestersInRange = semesterService.findSemestersFromTo(firstSemester, lastSemester);

        // 5. Pro Semester: vorhandener Plan mit seinen Belegungen, sonst eine Luecke
        Map<Long, SemesterPlan> planBySemesterId = semesterPlans.stream()
                .collect(Collectors.toMap(plan -> plan.getSemester().getId(), Function.identity()));

        List<SemesterPlanResponseDTO> result = new ArrayList<>();
        for (Semester semester : semestersInRange)
        {
            SemesterPlan semesterPlan = planBySemesterId.get(semester.getId());
            if (semesterPlan == null)
            {
                result.add(toGapResponse(semester));
            } else
            {
                result.add(toResponse(semesterPlan, findEnrollmentsOfSemesterPlan(semesterPlan, allEnrollments)));
            }
        }
        return result;
    }

    // Entfernt einen leeren Semesterplan der Test-Studentin (letzter oder mittlerer).
    // Ein entfernter mittlerer Plan erscheint im GET danach als Luecke.
    public void deleteSemesterPlan(Long semesterPlanId)
    {
        // 1. Plan der Studentin suchen, sonst 404 Not Found (auch bei Plaenen anderer Studentinnen)
        SemesterPlan semesterPlan = semesterPlanRepository.findByIdAndUserId(semesterPlanId, TEST_STUDENT_ID)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Semesterplan " + semesterPlanId + " nicht gefunden."));

        // 2. Enthaelt der Plan noch Module? Dann 409 Conflict
        String label = semesterPlan.getSemester().getSemesterLabel();
        if (enrollmentRepository.existsBySemesterPlanId(semesterPlanId))
        {
            throw new ConflictException("Semesterplan " + label
                    + " enthaelt noch Module. Bitte zuerst entfernen oder verschieben.");
        }

        // 3. Loeschen. Wird genau zwischen Pruefung und Loeschen ein Modul eingeplant, greift der
        //    Fremdschluessel der Belegung -> ebenfalls 409 (GlobalExceptionHandler), kein 500.
        semesterPlanRepository.delete(semesterPlan);
        LOG.info("Semesterplan {} ({}) entfernt", semesterPlanId, label);
    }

    // Sucht aus allen geladenen Belegungen die des einen Plans heraus und wandelt sie in DTOs um
    private static List<EnrollmentResponseDTO> findEnrollmentsOfSemesterPlan(SemesterPlan semesterPlan, List<Enrollment> allEnrollments)
    {
        List<EnrollmentResponseDTO> enrollmentsOfPlan = new ArrayList<>();
        for (Enrollment enrollment : allEnrollments)
        {
            if (enrollment.getSemesterPlan().getId().equals(semesterPlan.getId()))
            {
                enrollmentsOfPlan.add(EnrollmentService.toResponse(enrollment));
            }
        }
        return enrollmentsOfPlan;
    }

    // Luecke: Semester ohne Plan zwischen erstem und letztem Plan. id ist null, weil es keinen Plan gibt;
    // ueber semesterId kann das Frontend die Luecke per POST /semesterplans wieder fuellen.
    private static SemesterPlanResponseDTO toGapResponse(Semester semester)
    {
        return new SemesterPlanResponseDTO(null, semester.getId(), semester.getSemesterLabel(), List.of());
    }

    // Wandelt die Entity in das Response-DTO um (POST: Belegungen leer, GET: mit Belegungen)
    // TODO: Im FE-Refinement anpassen: JSON-Feld modules -> enrollments, hier im DTO (SemesterPlanResponseDTO)
    //  und im Frontend plan.modules (Interface Semesterplan). Nur gemeinsam aendern, sonst bricht die Planansicht.
    private static SemesterPlanResponseDTO toResponse(SemesterPlan semesterPlan, List<EnrollmentResponseDTO> enrollments)
    {
        return new SemesterPlanResponseDTO(
                semesterPlan.getId(),
                semesterPlan.getSemester().getId(),
                semesterPlan.getSemester().getSemesterLabel(),
                enrollments
        );
    }
}
