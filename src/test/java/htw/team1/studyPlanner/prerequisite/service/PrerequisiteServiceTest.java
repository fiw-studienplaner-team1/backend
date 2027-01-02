package htw.team1.studyPlanner.prerequisite.service;

import htw.team1.studyPlanner.enrollment.entity.Enrollment;
import htw.team1.studyPlanner.enrollment.repository.EnrollmentRepository;
import htw.team1.studyPlanner.enrollment.service.EnrollmentStatusService;
import htw.team1.studyPlanner.enums.Cycle;
import htw.team1.studyPlanner.enums.EnrollmentStatus;
import htw.team1.studyPlanner.enums.PrerequisiteMode;
import htw.team1.studyPlanner.exception.ResourceNotFoundException;
import htw.team1.studyPlanner.module.entity.StudyModule;
import htw.team1.studyPlanner.module.repository.ModuleRepository;
import htw.team1.studyPlanner.moduleoffering.entity.ModuleOffering;
import htw.team1.studyPlanner.prerequisite.dto.AllPrerequisitesOfModuleResponseDTO;
import htw.team1.studyPlanner.prerequisite.dto.EctsPrerequisiteResponseDTO;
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
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

// Testet nur die Logik im PrerequisiteService. Repositories und EnrollmentStatusService
// sind Attrappen (Mockito), die feste Testdaten zurueckgeben. Keine Datenbank noetig.
@ExtendWith(MockitoExtension.class)
class PrerequisiteServiceTest
{
    private static final Long STUDENT_ID = 1L;

    @Mock private SemesterPlanRepository semesterPlanRepository;
    @Mock private EnrollmentRepository enrollmentRepository;
    @Mock private EnrollmentStatusService enrollmentStatusService;
    @Mock private PrerequisiteRepository prerequisiteRepository;
    @Mock private ModuleRepository moduleRepository;
    @Mock private EctsPrerequisiteRepository ectsPrerequisiteRepository;

    @InjectMocks private PrerequisiteService prerequisiteService;

    // Drei Semesterplaene hintereinander
    private SemesterPlan wise25;
    private SemesterPlan sose26;
    private SemesterPlan wise26;

    private StudyModule prog1;
    private StudyModule seProjekt;
    private StudyModule fachpraktikum;
    private StudyModule bachelorarbeit;
    private StudyModule kolloquium;

    // Belegungen und ihr Status, werden pro Test befuellt
    private final List<Enrollment> enrollments = new ArrayList<>();
    private final Map<Long, EnrollmentStatus> statusByEnrollmentId = new HashMap<>();
    private long nextEnrollmentId = 1;
    private long nextFillerModuleId = 100;

    @BeforeEach
    void setUp()
    {
        wise25 = plan(1L, Cycle.WISE, 2025, LocalDate.of(2025, 10, 1), LocalDate.of(2026, 3, 31));
        sose26 = plan(2L, Cycle.SOSE, 2026, LocalDate.of(2026, 4, 1), LocalDate.of(2026, 9, 30));
        wise26 = plan(3L, Cycle.WISE, 2026, LocalDate.of(2026, 10, 1), LocalDate.of(2027, 3, 31));

        prog1 = module(1L, "B11", "Programmierung 1", 6);
        seProjekt = module(16L, "B34", "Softwareentwicklungsprojekt", 10);
        fachpraktikum = module(24L, "B43", "Fachpraktikum", 20);
        kolloquium = module(35L, "B65", "Bachelorseminar und Abschlusskolloquium", 3);
        bachelorarbeit = module(37L, "B66", "Bachelorarbeit", 12);

        // Standard: Plaene, Belegungen und Status der Studentin, keine Voraussetzungen
        lenient().when(semesterPlanRepository.findByUserIdOrderBySemesterStartDateAsc(STUDENT_ID))
                .thenReturn(List.of(wise25, sose26, wise26));
        lenient().when(enrollmentRepository.findBySemesterPlanIn(anyList())).thenReturn(enrollments);
        lenient().when(enrollmentStatusService.getStatusByEnrollmentId(eq(STUDENT_ID), anyList())).thenReturn(statusByEnrollmentId);
        lenient().when(prerequisiteRepository.findBySuccessorModule_ModuleNumber(anyString())).thenReturn(List.of());
        lenient().when(ectsPrerequisiteRepository.findEctsPrerequisitesByStudyModule_ModuleNumber(anyString()))
                .thenReturn(List.of());
    }

    // --- Modul-Voraussetzungen ---

    @Test
    void findAllPrerequisitesOfModule_withPredecessorNotEnrolled_shouldReturnStatusOffenAndNotFulfilled()
    {
        givenModulePrerequisite(seProjekt, prog1, PrerequisiteMode.NOTWENDIG);

        PrerequisiteResponseDTO result = checkModulePrerequisite(seProjekt, wise26);

        assertEquals(EnrollmentStatus.OFFEN, result.enrollmentStatus());
        assertFalse(result.fulfilled());
    }

    @Test
    void findAllPrerequisitesOfModule_withPredecessorEnrolledEarlier_shouldBeFulfilled()
    {
        givenModulePrerequisite(seProjekt, prog1, PrerequisiteMode.NOTWENDIG);
        enroll(prog1, wise25, EnrollmentStatus.BELEGT);

        PrerequisiteResponseDTO result = checkModulePrerequisite(seProjekt, wise26);

        assertEquals(EnrollmentStatus.BELEGT, result.enrollmentStatus());
        assertTrue(result.fulfilled());
    }

    @Test
    void findAllPrerequisitesOfModule_withPredecessorPassedEarlier_shouldBeFulfilled()
    {
        givenModulePrerequisite(seProjekt, prog1, PrerequisiteMode.NOTWENDIG);
        enroll(prog1, wise25, EnrollmentStatus.BESTANDEN);

        PrerequisiteResponseDTO result = checkModulePrerequisite(seProjekt, wise26);

        assertEquals(EnrollmentStatus.BESTANDEN, result.enrollmentStatus());
        assertTrue(result.fulfilled());
    }

    @Test
    void findAllPrerequisitesOfModule_withPredecessorFailedEarlier_shouldNotBeFulfilled()
    {
        givenModulePrerequisite(seProjekt, prog1, PrerequisiteMode.NOTWENDIG);
        enroll(prog1, wise25, EnrollmentStatus.NICHT_BESTANDEN);

        PrerequisiteResponseDTO result = checkModulePrerequisite(seProjekt, wise26);

        assertEquals(EnrollmentStatus.NICHT_BESTANDEN, result.enrollmentStatus());
        assertFalse(result.fulfilled());
    }

    @Test
    void findAllPrerequisitesOfModule_withPredecessorFailedAndRepeated_shouldBeFulfilled()
    {
        givenModulePrerequisite(seProjekt, prog1, PrerequisiteMode.NOTWENDIG);
        enroll(prog1, wise25, EnrollmentStatus.NICHT_BESTANDEN);
        enroll(prog1, sose26, EnrollmentStatus.BELEGT);

        PrerequisiteResponseDTO result = checkModulePrerequisite(seProjekt, wise26);

        assertEquals(EnrollmentStatus.BELEGT, result.enrollmentStatus());
        assertTrue(result.fulfilled());
    }

    @Test
    void findAllPrerequisitesOfModule_withPredecessorInSameSemesterNotAllowed_shouldNotBeFulfilled()
    {
        givenModulePrerequisite(seProjekt, prog1, PrerequisiteMode.NOTWENDIG);
        enroll(prog1, wise26, EnrollmentStatus.BELEGT);

        PrerequisiteResponseDTO result = checkModulePrerequisite(seProjekt, wise26);

        assertFalse(result.fulfilled());
    }

    @Test
    void findAllPrerequisitesOfModule_withPredecessorInSameSemesterAllowed_shouldBeFulfilled()
    {
        givenModulePrerequisite(kolloquium, bachelorarbeit, PrerequisiteMode.NOTWENDIG_ABER_IM_SELBEN_SEMESTER_ERLAUBT);
        enroll(bachelorarbeit, wise26, EnrollmentStatus.BELEGT);

        PrerequisiteResponseDTO result = checkModulePrerequisite(kolloquium, wise26);

        assertTrue(result.fulfilled());
    }

    @Test
    void findAllPrerequisitesOfModule_withPredecessorEnrolledLater_shouldNotBeFulfilled()
    {
        givenModulePrerequisite(seProjekt, prog1, PrerequisiteMode.NOTWENDIG);
        enroll(prog1, wise26, EnrollmentStatus.BELEGT);

        PrerequisiteResponseDTO result = checkModulePrerequisite(seProjekt, sose26);

        assertFalse(result.fulfilled());
    }

    // --- ECTS-Voraussetzungen ---

    @Test
    void findAllPrerequisitesOfModule_withEnoughEctsBefore_shouldBeFulfilled()
    {
        givenEctsPrerequisites(fachpraktikum, ects(fachpraktikum, 60, PrerequisiteMode.NOTWENDIG));
        enrollFiller(60, wise25, EnrollmentStatus.BELEGT);

        EctsPrerequisiteResponseDTO result = checkEctsPrerequisite(fachpraktikum, wise26, 60);

        assertEquals(60, result.achievedEcts());
        assertTrue(result.fulfilled());
    }

    @Test
    void findAllPrerequisitesOfModule_withTooFewEctsBefore_shouldNotBeFulfilled()
    {
        givenEctsPrerequisites(fachpraktikum, ects(fachpraktikum, 60, PrerequisiteMode.NOTWENDIG));
        enrollFiller(59, wise25, EnrollmentStatus.BELEGT);

        EctsPrerequisiteResponseDTO result = checkEctsPrerequisite(fachpraktikum, wise26, 60);

        assertEquals(59, result.achievedEcts());
        assertFalse(result.fulfilled());
    }

    @Test
    void findAllPrerequisitesOfModule_withFailedEnrollments_shouldNotCountTheirEcts()
    {
        givenEctsPrerequisites(fachpraktikum, ects(fachpraktikum, 60, PrerequisiteMode.NOTWENDIG));
        enrollFiller(60, wise25, EnrollmentStatus.NICHT_BESTANDEN);

        EctsPrerequisiteResponseDTO result = checkEctsPrerequisite(fachpraktikum, wise26, 60);

        assertEquals(0, result.achievedEcts());
        assertFalse(result.fulfilled());
    }

    @Test
    void findAllPrerequisitesOfModule_withEctsInSameSemester_shouldOnlyCountIfAllowed()
    {
        givenEctsPrerequisites(fachpraktikum, ects(fachpraktikum, 60, PrerequisiteMode.NOTWENDIG));
        givenEctsPrerequisites(kolloquium, ects(kolloquium, 177, PrerequisiteMode.NOTWENDIG_ABER_IM_SELBEN_SEMESTER_ERLAUBT));
        enrollFiller(5, wise26, EnrollmentStatus.BELEGT);

        assertEquals(0, checkEctsPrerequisite(fachpraktikum, wise26, 60).achievedEcts());
        assertEquals(5, checkEctsPrerequisite(kolloquium, wise26, 177).achievedEcts());
    }

    @Test
    void findAllPrerequisitesOfModule_withCheckedModuleEnrolled_shouldNotCountItsOwnEcts()
    {
        givenEctsPrerequisites(kolloquium, ects(kolloquium, 177, PrerequisiteMode.NOTWENDIG_ABER_IM_SELBEN_SEMESTER_ERLAUBT));
        enrollFiller(177, wise25, EnrollmentStatus.BESTANDEN);
        enroll(kolloquium, wise26, EnrollmentStatus.BELEGT);

        EctsPrerequisiteResponseDTO result = checkEctsPrerequisite(kolloquium, wise26, 177);

        assertEquals(177, result.achievedEcts());
        assertTrue(result.fulfilled());
    }

    @Test
    void findAllPrerequisitesOfModule_withModuleEnrolledTwice_shouldCountEctsOnce()
    {
        givenEctsPrerequisites(fachpraktikum, ects(fachpraktikum, 60, PrerequisiteMode.NOTWENDIG));
        enroll(prog1, wise25, EnrollmentStatus.BELEGT);
        enroll(prog1, sose26, EnrollmentStatus.BELEGT);

        EctsPrerequisiteResponseDTO result = checkEctsPrerequisite(fachpraktikum, wise26, 60);

        assertEquals(6, result.achievedEcts());
    }

    // --- Bachelorarbeit ---

    @Test
    void findAllPrerequisitesOfModule_withBachelorThesisBelow141Ects_shouldFulfillNothing()
    {
        givenBachelorThesisPrerequisites();
        enrollFiller(140, wise25, EnrollmentStatus.BESTANDEN);

        AllPrerequisitesOfModuleResponseDTO result = check(bachelorarbeit, wise26);

        assertFalse(findEcts(result, 141).fulfilled());
        assertFalse(findEcts(result, 151).fulfilled());
    }

    @Test
    void findAllPrerequisitesOfModule_withBachelorThesisBetween141And150Ects_shouldOnlyFulfillAufAntrag()
    {
        givenBachelorThesisPrerequisites();
        enrollFiller(145, wise25, EnrollmentStatus.BESTANDEN);

        AllPrerequisitesOfModuleResponseDTO result = check(bachelorarbeit, wise26);

        assertTrue(findEcts(result, 141).fulfilled());
        assertFalse(findEcts(result, 151).fulfilled());
    }

    @Test
    void findAllPrerequisitesOfModule_withBachelorThesisFrom151Ects_shouldFulfillBoth()
    {
        givenBachelorThesisPrerequisites();
        enrollFiller(151, wise25, EnrollmentStatus.BESTANDEN);

        AllPrerequisitesOfModuleResponseDTO result = check(bachelorarbeit, wise26);

        assertTrue(findEcts(result, 141).fulfilled());
        assertTrue(findEcts(result, 151).fulfilled());
    }

    // --- Fehlerfaelle ---

    @Test
    void findAllPrerequisitesOfModule_withUnknownModule_shouldThrowResourceNotFound()
    {
        when(moduleRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> prerequisiteService.findAllPrerequisitesOfModule(STUDENT_ID, 999L, wise26.getId()));
    }

    @Test
    void findAllPrerequisitesOfModule_withUnknownSemesterPlan_shouldThrowResourceNotFound()
    {
        givenModuleExists(seProjekt);

        assertThrows(ResourceNotFoundException.class,
                () -> prerequisiteService.findAllPrerequisitesOfModule(STUDENT_ID, seProjekt.getId(), 999L));
    }

    // --- Hilfsmethoden: Pruefung ausfuehren ---

    private AllPrerequisitesOfModuleResponseDTO check(StudyModule module, SemesterPlan targetPlan)
    {
        givenModuleExists(module);
        return prerequisiteService.findAllPrerequisitesOfModule(STUDENT_ID, module.getId(), targetPlan.getId());
    }

    private PrerequisiteResponseDTO checkModulePrerequisite(StudyModule module, SemesterPlan targetPlan)
    {
        return check(module, targetPlan).modulePrerequisites().get(0);
    }

    private EctsPrerequisiteResponseDTO checkEctsPrerequisite(StudyModule module, SemesterPlan targetPlan, int minimumEcts)
    {
        return findEcts(check(module, targetPlan), minimumEcts);
    }

    private EctsPrerequisiteResponseDTO findEcts(AllPrerequisitesOfModuleResponseDTO result, int minimumEcts)
    {
        return result.ectsPrerequisites().stream()
                .filter(e -> e.minimumEcts() == minimumEcts)
                .findFirst()
                .orElseThrow();
    }

    // --- Hilfsmethoden: Testdaten anlegen ---

    private SemesterPlan plan(Long id, Cycle cycle, int year, LocalDate start, LocalDate end)
    {
        SemesterPlan plan = new SemesterPlan();
        ReflectionTestUtils.setField(plan, "id", id);
        plan.setSemester(new Semester(cycle, year, start, end));
        return plan;
    }

    private StudyModule module(Long id, String moduleNumber, String name, int ects)
    {
        StudyModule module = new StudyModule();
        ReflectionTestUtils.setField(module, "id", id);
        module.setModuleNumber(moduleNumber);
        module.setName(name);
        module.setEcts(ects);
        return module;
    }

    // Legt eine Belegung an und merkt sich ihren Status
    private void enroll(StudyModule module, SemesterPlan plan, EnrollmentStatus status)
    {
        ModuleOffering offering = mock(ModuleOffering.class);
        lenient().when(offering.getModule()).thenReturn(module);

        Enrollment enrollment = new Enrollment();
        ReflectionTestUtils.setField(enrollment, "id", nextEnrollmentId++);
        enrollment.setSemesterPlan(plan);
        enrollment.setModuleOffering(offering);

        enrollments.add(enrollment);
        statusByEnrollmentId.put(enrollment.getId(), status);
    }

    // Legt ein Platzhalter-Modul mit genau so vielen ECTS an und belegt es
    private void enrollFiller(int ects, SemesterPlan plan, EnrollmentStatus status)
    {
        long id = nextFillerModuleId++;
        enroll(module(id, "F" + id, "Fuellmodul " + id, ects), plan, status);
    }

    private void givenModuleExists(StudyModule module)
    {
        when(moduleRepository.findById(module.getId())).thenReturn(Optional.of(module));
    }

    private void givenModulePrerequisite(StudyModule successor, StudyModule predecessor, PrerequisiteMode mode)
    {
        Prerequisite prerequisite = new Prerequisite();
        prerequisite.setSuccessorModule(successor);
        prerequisite.setPredecessorModule(predecessor);
        prerequisite.setPrerequisiteMode(mode);

        when(prerequisiteRepository.findBySuccessorModule_ModuleNumber(successor.getModuleNumber()))
                .thenReturn(List.of(prerequisite));
    }

    private EctsPrerequisite ects(StudyModule module, int minimumEcts, PrerequisiteMode mode)
    {
        EctsPrerequisite ectsPrerequisite = new EctsPrerequisite();
        ectsPrerequisite.setStudyModule(module);
        ectsPrerequisite.setMinimumEcts(minimumEcts);
        ectsPrerequisite.setPrerequisiteMode(mode);
        return ectsPrerequisite;
    }

    private void givenEctsPrerequisites(StudyModule module, EctsPrerequisite... ectsPrerequisites)
    {
        when(ectsPrerequisiteRepository.findEctsPrerequisitesByStudyModule_ModuleNumber(module.getModuleNumber()))
                .thenReturn(List.of(ectsPrerequisites));
    }

    private void givenBachelorThesisPrerequisites()
    {
        givenEctsPrerequisites(bachelorarbeit,
                ects(bachelorarbeit, 141, PrerequisiteMode.NOTWENDIG_AUF_ANTRAG),
                ects(bachelorarbeit, 151, PrerequisiteMode.EMPFOHLEN));
    }
}