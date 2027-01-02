package htw.team1.studyPlanner.prerequisite.service;

import htw.team1.studyPlanner.enrollment.entity.Enrollment;
import htw.team1.studyPlanner.enrollment.repository.EnrollmentRepository;
import htw.team1.studyPlanner.enrollment.service.EnrollmentStatusService;
import htw.team1.studyPlanner.enums.Cycle;
import htw.team1.studyPlanner.enums.EnrollmentStatus;
import htw.team1.studyPlanner.enums.PrerequisiteMode;
import htw.team1.studyPlanner.exception.InvalidRequestException;
import htw.team1.studyPlanner.exception.ResourceNotFoundException;
import htw.team1.studyPlanner.module.entity.StudyModule;
import htw.team1.studyPlanner.module.repository.ModuleRepository;
import htw.team1.studyPlanner.moduleoffering.entity.ModuleOffering;
import htw.team1.studyPlanner.prerequisite.dto.EnrollmentPrerequisitesResponseDTO;
import htw.team1.studyPlanner.prerequisite.dto.PlannedChangeDTO;
import htw.team1.studyPlanner.prerequisite.dto.PrerequisiteCheckRequestDTO;
import htw.team1.studyPlanner.prerequisite.dto.PrerequisiteResponseDTO;
import htw.team1.studyPlanner.prerequisite.entity.EctsPrerequisite;
import htw.team1.studyPlanner.prerequisite.entity.Prerequisite;
import htw.team1.studyPlanner.prerequisite.repository.EctsPrerequisiteRepository;
import htw.team1.studyPlanner.prerequisite.repository.PrerequisiteRepository;
import htw.team1.studyPlanner.semester.entity.Semester;
import htw.team1.studyPlanner.semesterplan.entity.SemesterPlan;
import htw.team1.studyPlanner.semesterplan.repository.SemesterPlanRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;

// Testet die Pruefung geplanter Aenderungen (POST /prerequisites/check) ohne Datenbank.
// Die Regeln selbst (wann ist eine Voraussetzung erfuellt?) testet der PrerequisiteCheckerTest.
@ExtendWith(MockitoExtension.class)
class PrerequisiteCheckTest
{
    private static final Long STUDENT_ID = 1L;

    @Mock private SemesterPlanRepository semesterPlanRepository;
    @Mock private EnrollmentRepository enrollmentRepository;
    @Mock private EnrollmentStatusService enrollmentStatusService;
    @Mock private PrerequisiteRepository prerequisiteRepository;
    @Mock private ModuleRepository moduleRepository;
    @Mock private EctsPrerequisiteRepository ectsPrerequisiteRepository;

    @InjectMocks private PrerequisiteService prerequisiteService;

    private SemesterPlan wise25;
    private SemesterPlan sose26;
    private SemesterPlan wise26;

    private StudyModule prog1;
    private StudyModule seProjekt;
    private StudyModule fachpraktikum;

    private final List<Enrollment> enrollments = new ArrayList<>();
    private final Map<Long, EnrollmentStatus> statusByEnrollmentId = new HashMap<>();
    private final List<Prerequisite> prerequisites = new ArrayList<>();
    private final List<EctsPrerequisite> ectsPrerequisites = new ArrayList<>();
    private long nextEnrollmentId = 1;

    @BeforeEach
    void setUp()
    {
        wise25 = plan(1L, Cycle.WISE, 2025, LocalDate.of(2025, 10, 1));
        sose26 = plan(2L, Cycle.SOSE, 2026, LocalDate.of(2026, 4, 1));
        wise26 = plan(3L, Cycle.WISE, 2026, LocalDate.of(2026, 10, 1));

        prog1 = module(1L, "B11", "Programmierung 1", 6);
        seProjekt = module(16L, "B34", "Softwareentwicklungsprojekt", 10);
        fachpraktikum = module(24L, "B43", "Fachpraktikum", 20);

        lenient().when(semesterPlanRepository.findByUserIdOrderBySemesterStartDateAsc(STUDENT_ID))
                .thenReturn(List.of(wise25, sose26, wise26));
        lenient().when(enrollmentRepository.findBySemesterPlanIn(anyList())).thenReturn(enrollments);
        lenient().when(enrollmentStatusService.getStatusByEnrollmentId(eq(STUDENT_ID), anyList())).thenReturn(statusByEnrollmentId);
        lenient().when(prerequisiteRepository.findAll()).thenReturn(prerequisites);
        lenient().when(ectsPrerequisiteRepository.findAll()).thenReturn(ectsPrerequisites);
        lenient().when(moduleRepository.findById(seProjekt.getId())).thenReturn(Optional.of(seProjekt));
    }

    // --- Aktueller Stand ---

    @Test
    void check_withoutChanges_shouldReturnCurrentStateOfAllEnrollmentsInSemesterOrder()
    {
        requires(seProjekt, prog1, PrerequisiteMode.NOTWENDIG);
        Long project = enroll(seProjekt, wise26, EnrollmentStatus.BELEGT);
        Long programming = enroll(prog1, wise25, EnrollmentStatus.BELEGT);

        List<EnrollmentPrerequisitesResponseDTO> result = check();

        assertEquals(List.of(programming, project), result.stream().map(EnrollmentPrerequisitesResponseDTO::enrollmentId).toList());
        PrerequisiteResponseDTO prerequisite = result.get(1).modulePrerequisites().get(0);
        assertTrue(prerequisite.fulfilled());
        assertFalse(prerequisite.newlyBroken());
        assertEquals("WiSe 2025/26", prerequisite.semesterLabel());
    }

    @Test
    void check_withoutChangesAndOpenPrerequisite_shouldNotBeNewlyBroken()
    {
        requires(seProjekt, prog1, PrerequisiteMode.NOTWENDIG);
        enroll(seProjekt, wise26, EnrollmentStatus.BELEGT);

        PrerequisiteResponseDTO prerequisite = check().get(0).modulePrerequisites().get(0);

        assertFalse(prerequisite.fulfilled());
        assertFalse(prerequisite.newlyBroken());
        assertNull(prerequisite.semesterLabel());
    }

    @Test
    void check_withExamAttempts_shouldNotCheckThoseEnrollments()
    {
        enroll(prog1, wise25, EnrollmentStatus.BESTANDEN);
        enroll(seProjekt, sose26, EnrollmentStatus.NICHT_BESTANDEN);

        assertTrue(check().isEmpty());
    }

    // --- Loeschen und Verschieben ---

    @Test
    void check_withPredecessorRemoved_shouldBeNewlyBroken()
    {
        requires(seProjekt, prog1, PrerequisiteMode.NOTWENDIG);
        Long programming = enroll(prog1, wise25, EnrollmentStatus.BELEGT);
        enroll(seProjekt, wise26, EnrollmentStatus.BELEGT);

        List<EnrollmentPrerequisitesResponseDTO> result = check(remove(programming));

        assertEquals(1, result.size());
        PrerequisiteResponseDTO prerequisite = result.get(0).modulePrerequisites().get(0);
        assertTrue(prerequisite.newlyBroken());
        assertEquals(EnrollmentStatus.OFFEN, prerequisite.enrollmentStatus());
        assertNull(prerequisite.semesterLabel());
    }

    @Test
    void check_withRecommendedPredecessorRemoved_shouldNotBeNewlyBroken()
    {
        requires(seProjekt, prog1, PrerequisiteMode.EMPFOHLEN);
        Long programming = enroll(prog1, wise25, EnrollmentStatus.BELEGT);
        enroll(seProjekt, wise26, EnrollmentStatus.BELEGT);

        PrerequisiteResponseDTO prerequisite = check(remove(programming)).get(0).modulePrerequisites().get(0);

        assertFalse(prerequisite.fulfilled());
        assertFalse(prerequisite.newlyBroken());
    }

    @Test
    void check_withPredecessorMovedToSameSemester_shouldBeNewlyBroken()
    {
        requires(seProjekt, prog1, PrerequisiteMode.NOTWENDIG);
        Long programming = enroll(prog1, wise25, EnrollmentStatus.BELEGT);
        Long project = enroll(seProjekt, wise26, EnrollmentStatus.BELEGT);

        PrerequisiteResponseDTO prerequisite = find(check(move(programming, wise26)), project).modulePrerequisites().get(0);

        assertTrue(prerequisite.newlyBroken());
        assertEquals("WiSe 2026/27", prerequisite.semesterLabel());
    }

    @Test
    void check_withSuccessorMovedBeforePredecessor_shouldBeNewlyBroken()
    {
        requires(seProjekt, prog1, PrerequisiteMode.NOTWENDIG);
        enroll(prog1, sose26, EnrollmentStatus.BELEGT);
        Long project = enroll(seProjekt, wise26, EnrollmentStatus.BELEGT);

        EnrollmentPrerequisitesResponseDTO result = find(check(move(project, wise25)), project);

        assertEquals(wise25.getId(), result.semesterPlanId());
        assertTrue(result.modulePrerequisites().get(0).newlyBroken());
    }

    @Test
    void check_withBothMovedTogether_shouldStayFulfilled()
    {
        requires(seProjekt, prog1, PrerequisiteMode.NOTWENDIG);
        Long programming = enroll(prog1, wise25, EnrollmentStatus.BELEGT);
        Long project = enroll(seProjekt, sose26, EnrollmentStatus.BELEGT);

        List<EnrollmentPrerequisitesResponseDTO> result = check(move(programming, sose26), move(project, wise26));

        assertTrue(find(result, project).modulePrerequisites().get(0).fulfilled());
    }

    @Test
    void check_withSemesterCleared_shouldBreakEctsPrerequisite()
    {
        requiresEcts(fachpraktikum, 16);
        Long programming = enroll(prog1, wise25, EnrollmentStatus.BELEGT);
        Long project = enroll(seProjekt, wise25, EnrollmentStatus.BELEGT);
        enroll(fachpraktikum, wise26, EnrollmentStatus.BELEGT);

        var ects = check(remove(programming), remove(project)).get(0).ectsPrerequisites().get(0);

        assertEquals(0, ects.achievedEcts());
        assertFalse(ects.fulfilled());
        assertTrue(ects.newlyBroken());
    }

    // Nur die Grenze auf Antrag gilt als notwendig, die regulaere (hoehere) ist empfohlen
    @Test
    void check_withBachelorThesisLimits_shouldOnlyReportLimitWithApplicationAsNewlyBroken()
    {
        requiresEcts(fachpraktikum, 10, PrerequisiteMode.NOTWENDIG_AUF_ANTRAG);
        requiresEcts(fachpraktikum, 16, PrerequisiteMode.EMPFOHLEN);
        Long programming = enroll(prog1, wise25, EnrollmentStatus.BELEGT);
        Long project = enroll(seProjekt, wise25, EnrollmentStatus.BELEGT);
        Long thesis = enroll(fachpraktikum, wise26, EnrollmentStatus.BELEGT);

        var withApplication = find(check(remove(programming)), thesis).ectsPrerequisites();   // noch 10 ECTS
        assertTrue(withApplication.get(0).fulfilled());
        assertFalse(withApplication.get(1).fulfilled());
        assertFalse(withApplication.get(1).newlyBroken());

        var tooFew = find(check(remove(project)), thesis).ectsPrerequisites();                // noch 6 ECTS
        assertTrue(tooFew.get(0).newlyBroken());
    }

    // --- Einplanen ---

    @Test
    void check_withNewModule_shouldCheckItWithoutEnrollmentIdAndNotAsNewlyBroken()
    {
        requires(seProjekt, prog1, PrerequisiteMode.NOTWENDIG);

        EnrollmentPrerequisitesResponseDTO result = check(add(seProjekt, sose26)).get(0);

        assertNull(result.enrollmentId());
        assertEquals(sose26.getId(), result.semesterPlanId());
        assertFalse(result.modulePrerequisites().get(0).fulfilled());
        assertFalse(result.modulePrerequisites().get(0).newlyBroken());
    }

    @Test
    void check_withNewModule_shouldCountItsEctsForLaterModules()
    {
        requiresEcts(fachpraktikum, 10);
        Long internship = enroll(fachpraktikum, wise26, EnrollmentStatus.BELEGT);

        assertTrue(find(check(add(seProjekt, sose26)), internship).ectsPrerequisites().get(0).fulfilled());
    }

    // --- Semester des Vorgaengers bei mehreren Belegungen ---

    @Test
    void check_withFailedAndRepeatedPredecessor_shouldReturnSemesterOfRepetition()
    {
        requires(seProjekt, prog1, PrerequisiteMode.NOTWENDIG);
        enroll(prog1, wise25, EnrollmentStatus.NICHT_BESTANDEN);
        enroll(prog1, sose26, EnrollmentStatus.BELEGT);
        Long project = enroll(seProjekt, wise26, EnrollmentStatus.BELEGT);

        assertEquals("SoSe 2026", find(check(), project).modulePrerequisites().get(0).semesterLabel());
    }

    @Test
    void check_withPassedPredecessor_shouldReturnSemesterOfPassedEnrollment()
    {
        requires(seProjekt, prog1, PrerequisiteMode.NOTWENDIG);
        enroll(prog1, wise25, EnrollmentStatus.NICHT_BESTANDEN);
        enroll(prog1, sose26, EnrollmentStatus.BESTANDEN);
        enroll(seProjekt, wise26, EnrollmentStatus.BELEGT);

        assertEquals("SoSe 2026", check().get(0).modulePrerequisites().get(0).semesterLabel());
    }

    @Test
    void check_withPredecessorFailedTwice_shouldReturnLastSemester()
    {
        requires(seProjekt, prog1, PrerequisiteMode.NOTWENDIG);
        enroll(prog1, wise25, EnrollmentStatus.NICHT_BESTANDEN);
        enroll(prog1, sose26, EnrollmentStatus.NICHT_BESTANDEN);
        enroll(seProjekt, wise26, EnrollmentStatus.BELEGT);

        PrerequisiteResponseDTO prerequisite = check().get(0).modulePrerequisites().get(0);

        assertEquals("SoSe 2026", prerequisite.semesterLabel());
        assertFalse(prerequisite.fulfilled());
    }

    // --- Fehlerfaelle ---

    @Test
    void check_withInvalidChanges_shouldThrowInvalidRequest()
    {
        Long programming = enroll(prog1, wise25, EnrollmentStatus.BELEGT);

        assertInvalid(new PlannedChangeDTO(null, null, sose26.getId()));                         // weder noch
        assertInvalid(new PlannedChangeDTO(programming, seProjekt.getId(), sose26.getId()));     // beides
        assertInvalid(new PlannedChangeDTO(null, seProjekt.getId(), null));                      // Einplanen ohne Ziel
        assertInvalid(move(programming, sose26), remove(programming));                           // Belegung doppelt
        assertInvalid(add(seProjekt, sose26), add(seProjekt, sose26));                           // Modul doppelt
        assertInvalid((PlannedChangeDTO) null);
        assertThrows(InvalidRequestException.class,
                () -> prerequisiteService.checkPlannedChanges(STUDENT_ID, new PrerequisiteCheckRequestDTO(null)));
    }

    @Test
    void check_withUnknownIds_shouldThrowResourceNotFound()
    {
        assertThrows(ResourceNotFoundException.class, () -> check(remove(999L)));
        assertThrows(ResourceNotFoundException.class, () -> check(new PlannedChangeDTO(null, 999L, sose26.getId())));
        assertThrows(ResourceNotFoundException.class, () -> check(new PlannedChangeDTO(null, seProjekt.getId(), 999L)));
    }

    // --- Hilfsmethoden ---

    private List<EnrollmentPrerequisitesResponseDTO> check(PlannedChangeDTO... changes)
    {
        return prerequisiteService.checkPlannedChanges(STUDENT_ID, new PrerequisiteCheckRequestDTO(Arrays.asList(changes)));
    }

    private void assertInvalid(PlannedChangeDTO... changes)
    {
        assertThrows(InvalidRequestException.class, () -> check(changes));
    }

    private static EnrollmentPrerequisitesResponseDTO find(List<EnrollmentPrerequisitesResponseDTO> result, Long enrollmentId)
    {
        return result.stream().filter(r -> enrollmentId.equals(r.enrollmentId())).findFirst().orElseThrow();
    }

    private static PlannedChangeDTO add(StudyModule module, SemesterPlan target)
    {
        return new PlannedChangeDTO(null, module.getId(), target.getId());
    }

    private static PlannedChangeDTO move(Long enrollmentId, SemesterPlan target)
    {
        return new PlannedChangeDTO(enrollmentId, null, target.getId());
    }

    private static PlannedChangeDTO remove(Long enrollmentId)
    {
        return new PlannedChangeDTO(enrollmentId, null, null);
    }

    private static SemesterPlan plan(Long id, Cycle cycle, int year, LocalDate start)
    {
        SemesterPlan plan = new SemesterPlan();
        ReflectionTestUtils.setField(plan, "id", id);
        plan.setSemester(new Semester(cycle, year, start, start.plusMonths(6).minusDays(1)));
        return plan;
    }

    private static StudyModule module(Long id, String moduleNumber, String name, int ects)
    {
        StudyModule module = new StudyModule();
        ReflectionTestUtils.setField(module, "id", id);
        module.setModuleNumber(moduleNumber);
        module.setName(name);
        module.setEcts(ects);
        return module;
    }

    // Legt eine Belegung mit Status an und gibt ihre ID zurueck
    private Long enroll(StudyModule module, SemesterPlan plan, EnrollmentStatus status)
    {
        ModuleOffering offering = new ModuleOffering();
        offering.setModule(module);

        Enrollment enrollment = new Enrollment();
        ReflectionTestUtils.setField(enrollment, "id", nextEnrollmentId++);
        enrollment.setSemesterPlan(plan);
        enrollment.setModuleOffering(offering);

        enrollments.add(enrollment);
        statusByEnrollmentId.put(enrollment.getId(), status);
        return enrollment.getId();
    }

    private void requires(StudyModule successor, StudyModule predecessor, PrerequisiteMode mode)
    {
        Prerequisite prerequisite = new Prerequisite();
        prerequisite.setSuccessorModule(successor);
        prerequisite.setPredecessorModule(predecessor);
        prerequisite.setPrerequisiteMode(mode);
        prerequisites.add(prerequisite);
    }

    private void requiresEcts(StudyModule module, int minimumEcts)
    {
        requiresEcts(module, minimumEcts, PrerequisiteMode.NOTWENDIG);
    }

    private void requiresEcts(StudyModule module, int minimumEcts, PrerequisiteMode mode)
    {
        EctsPrerequisite ectsPrerequisite = new EctsPrerequisite();
        ectsPrerequisite.setStudyModule(module);
        ectsPrerequisite.setMinimumEcts(minimumEcts);
        ectsPrerequisite.setPrerequisiteMode(mode);
        ectsPrerequisites.add(ectsPrerequisite);
    }
}
