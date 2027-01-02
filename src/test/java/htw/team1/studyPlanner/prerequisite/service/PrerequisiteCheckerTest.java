package htw.team1.studyPlanner.prerequisite.service;

import htw.team1.studyPlanner.enums.Cycle;
import htw.team1.studyPlanner.enums.EnrollmentStatus;
import htw.team1.studyPlanner.enums.PrerequisiteMode;
import htw.team1.studyPlanner.module.entity.StudyModule;
import htw.team1.studyPlanner.prerequisite.dto.EctsPrerequisiteResponseDTO;
import htw.team1.studyPlanner.prerequisite.dto.PrerequisiteResponseDTO;
import htw.team1.studyPlanner.prerequisite.entity.EctsPrerequisite;
import htw.team1.studyPlanner.prerequisite.entity.Prerequisite;
import htw.team1.studyPlanner.semester.entity.Semester;
import htw.team1.studyPlanner.semesterplan.entity.SemesterPlan;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

// Testet die Regeln der Voraussetzungspruefung: Wann ist eine Modul- oder ECTS-Voraussetzung erfuellt?
// Braucht weder Datenbank noch Mocks, weil der PrerequisiteChecker alle Daten uebergeben bekommt.
class PrerequisiteCheckerTest
{
    // Drei Semesterplaene hintereinander
    private SemesterPlan wise25;
    private SemesterPlan sose26;
    private SemesterPlan wise26;

    private StudyModule prog1;
    private StudyModule seProjekt;
    private StudyModule fachpraktikum;
    private StudyModule bachelorarbeit;
    private StudyModule kolloquium;

    // Planungsstand und Voraussetzungen, werden pro Test befuellt
    private final List<PlannedModule> plannedModules = new ArrayList<>();
    private final List<Prerequisite> prerequisites = new ArrayList<>();
    private final List<EctsPrerequisite> ectsPrerequisites = new ArrayList<>();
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
    }

    // --- Modul-Voraussetzungen ---

    @Test
    void check_withPredecessorNotEnrolled_shouldReturnStatusOffenAndNotFulfilled()
    {
        givenModulePrerequisite(seProjekt, prog1, PrerequisiteMode.NOTWENDIG);

        PrerequisiteResponseDTO result = checkModulePrerequisite(seProjekt, wise26);

        assertEquals(EnrollmentStatus.OFFEN, result.enrollmentStatus());
        assertFalse(result.fulfilled());
    }

    @Test
    void check_withPredecessorEnrolledEarlier_shouldBeFulfilled()
    {
        givenModulePrerequisite(seProjekt, prog1, PrerequisiteMode.NOTWENDIG);
        enroll(prog1, wise25, EnrollmentStatus.BELEGT);

        PrerequisiteResponseDTO result = checkModulePrerequisite(seProjekt, wise26);

        assertEquals(EnrollmentStatus.BELEGT, result.enrollmentStatus());
        assertTrue(result.fulfilled());
    }

    @Test
    void check_withPredecessorPassedEarlier_shouldBeFulfilled()
    {
        givenModulePrerequisite(seProjekt, prog1, PrerequisiteMode.NOTWENDIG);
        enroll(prog1, wise25, EnrollmentStatus.BESTANDEN);

        PrerequisiteResponseDTO result = checkModulePrerequisite(seProjekt, wise26);

        assertEquals(EnrollmentStatus.BESTANDEN, result.enrollmentStatus());
        assertTrue(result.fulfilled());
    }

    @Test
    void check_withPredecessorFailedEarlier_shouldNotBeFulfilled()
    {
        givenModulePrerequisite(seProjekt, prog1, PrerequisiteMode.NOTWENDIG);
        enroll(prog1, wise25, EnrollmentStatus.NICHT_BESTANDEN);

        PrerequisiteResponseDTO result = checkModulePrerequisite(seProjekt, wise26);

        assertEquals(EnrollmentStatus.NICHT_BESTANDEN, result.enrollmentStatus());
        assertFalse(result.fulfilled());
    }

    @Test
    void check_withPredecessorFailedAndRepeated_shouldBeFulfilled()
    {
        givenModulePrerequisite(seProjekt, prog1, PrerequisiteMode.NOTWENDIG);
        enroll(prog1, wise25, EnrollmentStatus.NICHT_BESTANDEN);
        enroll(prog1, sose26, EnrollmentStatus.BELEGT);

        PrerequisiteResponseDTO result = checkModulePrerequisite(seProjekt, wise26);

        assertEquals(EnrollmentStatus.BELEGT, result.enrollmentStatus());
        assertTrue(result.fulfilled());
    }

    @Test
    void check_withPredecessorInSameSemesterNotAllowed_shouldNotBeFulfilled()
    {
        givenModulePrerequisite(seProjekt, prog1, PrerequisiteMode.NOTWENDIG);
        enroll(prog1, wise26, EnrollmentStatus.BELEGT);

        PrerequisiteResponseDTO result = checkModulePrerequisite(seProjekt, wise26);

        assertFalse(result.fulfilled());
    }

    @Test
    void check_withPredecessorInSameSemesterAllowed_shouldBeFulfilled()
    {
        givenModulePrerequisite(kolloquium, bachelorarbeit, PrerequisiteMode.NOTWENDIG_ABER_IM_SELBEN_SEMESTER_ERLAUBT);
        enroll(bachelorarbeit, wise26, EnrollmentStatus.BELEGT);

        PrerequisiteResponseDTO result = checkModulePrerequisite(kolloquium, wise26);

        assertTrue(result.fulfilled());
    }

    @Test
    void check_withPredecessorEnrolledLater_shouldNotBeFulfilled()
    {
        givenModulePrerequisite(seProjekt, prog1, PrerequisiteMode.NOTWENDIG);
        enroll(prog1, wise26, EnrollmentStatus.BELEGT);

        PrerequisiteResponseDTO result = checkModulePrerequisite(seProjekt, sose26);

        assertFalse(result.fulfilled());
    }

    // --- ECTS-Voraussetzungen ---

    @Test
    void check_withEnoughEctsBefore_shouldBeFulfilled()
    {
        givenEctsPrerequisites(ects(fachpraktikum, 60, PrerequisiteMode.NOTWENDIG));
        enrollFiller(60, wise25, EnrollmentStatus.BELEGT);

        EctsPrerequisiteResponseDTO result = checkEctsPrerequisite(fachpraktikum, wise26, 60);

        assertEquals(60, result.achievedEcts());
        assertTrue(result.fulfilled());
    }

    @Test
    void check_withTooFewEctsBefore_shouldNotBeFulfilled()
    {
        givenEctsPrerequisites(ects(fachpraktikum, 60, PrerequisiteMode.NOTWENDIG));
        enrollFiller(59, wise25, EnrollmentStatus.BELEGT);

        EctsPrerequisiteResponseDTO result = checkEctsPrerequisite(fachpraktikum, wise26, 60);

        assertEquals(59, result.achievedEcts());
        assertFalse(result.fulfilled());
    }

    @Test
    void check_withFailedEnrollments_shouldNotCountTheirEcts()
    {
        givenEctsPrerequisites(ects(fachpraktikum, 60, PrerequisiteMode.NOTWENDIG));
        enrollFiller(60, wise25, EnrollmentStatus.NICHT_BESTANDEN);

        EctsPrerequisiteResponseDTO result = checkEctsPrerequisite(fachpraktikum, wise26, 60);

        assertEquals(0, result.achievedEcts());
        assertFalse(result.fulfilled());
    }

    @Test
    void check_withEctsInSameSemester_shouldOnlyCountIfAllowed()
    {
        givenEctsPrerequisites(ects(fachpraktikum, 60, PrerequisiteMode.NOTWENDIG));
        givenEctsPrerequisites(ects(kolloquium, 177, PrerequisiteMode.NOTWENDIG_ABER_IM_SELBEN_SEMESTER_ERLAUBT));
        enrollFiller(5, wise26, EnrollmentStatus.BELEGT);

        assertEquals(0, checkEctsPrerequisite(fachpraktikum, wise26, 60).achievedEcts());
        assertEquals(5, checkEctsPrerequisite(kolloquium, wise26, 177).achievedEcts());
    }

    @Test
    void check_withCheckedModuleEnrolled_shouldNotCountItsOwnEcts()
    {
        givenEctsPrerequisites(ects(kolloquium, 177, PrerequisiteMode.NOTWENDIG_ABER_IM_SELBEN_SEMESTER_ERLAUBT));
        enrollFiller(177, wise25, EnrollmentStatus.BESTANDEN);
        enroll(kolloquium, wise26, EnrollmentStatus.BELEGT);

        EctsPrerequisiteResponseDTO result = checkEctsPrerequisite(kolloquium, wise26, 177);

        assertEquals(177, result.achievedEcts());
        assertTrue(result.fulfilled());
    }

    @Test
    void check_withModuleEnrolledTwice_shouldCountEctsOnce()
    {
        givenEctsPrerequisites(ects(fachpraktikum, 60, PrerequisiteMode.NOTWENDIG));
        enroll(prog1, wise25, EnrollmentStatus.BELEGT);
        enroll(prog1, sose26, EnrollmentStatus.BELEGT);

        EctsPrerequisiteResponseDTO result = checkEctsPrerequisite(fachpraktikum, wise26, 60);

        assertEquals(6, result.achievedEcts());
    }

    // --- Bachelorarbeit ---

    @Test
    void check_withBachelorThesisBelow141Ects_shouldFulfillNothing()
    {
        givenBachelorThesisPrerequisites();
        enrollFiller(140, wise25, EnrollmentStatus.BESTANDEN);

        assertFalse(checkEctsPrerequisite(bachelorarbeit, wise26, 141).fulfilled());
        assertFalse(checkEctsPrerequisite(bachelorarbeit, wise26, 151).fulfilled());
    }

    @Test
    void check_withBachelorThesisBetween141And150Ects_shouldOnlyFulfillAufAntrag()
    {
        givenBachelorThesisPrerequisites();
        enrollFiller(145, wise25, EnrollmentStatus.BESTANDEN);

        assertTrue(checkEctsPrerequisite(bachelorarbeit, wise26, 141).fulfilled());
        assertFalse(checkEctsPrerequisite(bachelorarbeit, wise26, 151).fulfilled());
    }

    @Test
    void check_withBachelorThesisFrom151Ects_shouldFulfillBoth()
    {
        givenBachelorThesisPrerequisites();
        enrollFiller(151, wise25, EnrollmentStatus.BESTANDEN);

        assertTrue(checkEctsPrerequisite(bachelorarbeit, wise26, 141).fulfilled());
        assertTrue(checkEctsPrerequisite(bachelorarbeit, wise26, 151).fulfilled());
    }

    // --- Hilfsmethoden: Pruefung ausfuehren ---

    private PrerequisiteResponseDTO checkModulePrerequisite(StudyModule module, SemesterPlan targetPlan)
    {
        Prerequisite prerequisite = prerequisites.stream()
                .filter(p -> p.getSuccessorModule() == module)
                .findFirst()
                .orElseThrow();
        return new PrerequisiteChecker(plannedModules).checkModulePrerequisite(prerequisite, targetPlan.getSemester());
    }

    private EctsPrerequisiteResponseDTO checkEctsPrerequisite(StudyModule module, SemesterPlan targetPlan, int minimumEcts)
    {
        EctsPrerequisite ectsPrerequisite = ectsPrerequisites.stream()
                .filter(e -> e.getStudyModule() == module && e.getMinimumEcts() == minimumEcts)
                .findFirst()
                .orElseThrow();
        return new PrerequisiteChecker(plannedModules).checkEctsPrerequisite(ectsPrerequisite, module.getId(), targetPlan.getSemester());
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

    private void enroll(StudyModule module, SemesterPlan plan, EnrollmentStatus status)
    {
        plannedModules.add(new PlannedModule(nextEnrollmentId++, module, plan, status));
    }

    // Legt ein Platzhalter-Modul mit genau so vielen ECTS an und belegt es
    private void enrollFiller(int ects, SemesterPlan plan, EnrollmentStatus status)
    {
        long id = nextFillerModuleId++;
        enroll(module(id, "F" + id, "Fuellmodul " + id, ects), plan, status);
    }

    private void givenModulePrerequisite(StudyModule successor, StudyModule predecessor, PrerequisiteMode mode)
    {
        Prerequisite prerequisite = new Prerequisite();
        prerequisite.setSuccessorModule(successor);
        prerequisite.setPredecessorModule(predecessor);
        prerequisite.setPrerequisiteMode(mode);
        prerequisites.add(prerequisite);
    }

    private EctsPrerequisite ects(StudyModule module, int minimumEcts, PrerequisiteMode mode)
    {
        EctsPrerequisite ectsPrerequisite = new EctsPrerequisite();
        ectsPrerequisite.setStudyModule(module);
        ectsPrerequisite.setMinimumEcts(minimumEcts);
        ectsPrerequisite.setPrerequisiteMode(mode);
        return ectsPrerequisite;
    }

    private void givenEctsPrerequisites(EctsPrerequisite... prerequisites)
    {
        ectsPrerequisites.addAll(List.of(prerequisites));
    }

    private void givenBachelorThesisPrerequisites()
    {
        givenEctsPrerequisites(
                ects(bachelorarbeit, 141, PrerequisiteMode.NOTWENDIG_AUF_ANTRAG),
                ects(bachelorarbeit, 151, PrerequisiteMode.EMPFOHLEN));
    }
}