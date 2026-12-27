package htw.team1.studyPlanner.semester.service;

import htw.team1.studyPlanner.enrollment.repository.EnrollmentRepository;
import htw.team1.studyPlanner.enums.Cycle;
import htw.team1.studyPlanner.examAttempt.repository.ExamAttemptRepository;
import htw.team1.studyPlanner.moduleoffering.repository.ModuleOfferingRepository;
import htw.team1.studyPlanner.semester.entity.Semester;
import htw.team1.studyPlanner.semester.repository.SemesterRepository;
import htw.team1.studyPlanner.semesterplan.repository.SemesterPlanRepository;
import htw.team1.studyPlanner.student.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

@SpringBootTest
class SemesterServiceTest
{

    @Autowired
    private SemesterService semesterService;

    @Autowired
    private SemesterRepository semesterRepository;

    @Autowired
    private ExamAttemptRepository examAttemptRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    private SemesterPlanRepository semesterPlanRepository;

    @Autowired
    private ModuleOfferingRepository moduleOfferingRepository;

    @Autowired
    private StudentRepository studentRepository;

    // Alle Testklassen teilen sich eine H2-Datenbank, und die Reihenfolge der Klassen haengt vom
    // Betriebssystem ab. Daten anderer Klassen koennen also noch auf Semester verweisen.
    // Reihenfolge wichtig: erst was auf andere Tabellen zeigt, dann das, worauf gezeigt wird.
    @BeforeEach
    void setUp()
    {
        examAttemptRepository.deleteAll();
        enrollmentRepository.deleteAll();
        semesterPlanRepository.deleteAll();
        moduleOfferingRepository.deleteAll();
        studentRepository.deleteAll();
        semesterRepository.deleteAll();
    }

    @Test
    void getOrCreate_WhenSummerSemesterMissing_ShouldCreateWithCorrectDates()
    {
        Semester result = semesterService.getOrCreate(Cycle.SOSE, 2029);

        assertThat(result.getId()).isNotNull();
        assertThat(result.getStartDate()).isEqualTo(LocalDate.of(2029, 4, 1));
        assertThat(result.getEndDate()).isEqualTo(LocalDate.of(2029, 9, 30));
    }

    @Test
    void getOrCreate_WhenWinterSemesterMissing_ShouldCreateWithCorrectDates()
    {
        Semester result = semesterService.getOrCreate(Cycle.WISE, 2029);

        assertThat(result.getId()).isNotNull();
        assertThat(result.getStartDate()).isEqualTo(LocalDate.of(2029, 10, 1));
        assertThat(result.getEndDate()).isEqualTo(LocalDate.of(2030, 3, 31));
    }

    @Test
    void getOrCreate_WhenSemesterAlreadyExists_ShouldReturnExistingWithoutDuplicate()
    {
        Semester result1 = semesterService.getOrCreate(Cycle.WISE, 2029);
        Semester result2 = semesterService.getOrCreate(Cycle.WISE, 2029);

        assertThat(result2.getId()).isEqualTo(result1.getId());
        assertThat(semesterRepository.count()).isEqualTo(1L);

    }

    @Test
    void getOrCreate_WhenTypeIsSonst_ShouldThrowException()
    {
        assertThatThrownBy(() -> semesterService.getOrCreate(Cycle.SONST, 2029))
                .isInstanceOf(IllegalArgumentException.class);

    }
    // ---------- Semester zu einem Datum ----------

    @Test
    void getOrCreateSemesterByDate_WhenAprilFirst_ShouldReturnSummerSemesterOfSameYear()
    {
        Semester result = semesterService.getOrCreateSemesterByDate(LocalDate.of(2027, 4, 1));

        assertThat(result.getCycle()).isEqualTo(Cycle.SOSE);
        assertThat(result.getYear()).isEqualTo(2027);
    }

    @Test
    void getOrCreateSemesterByDate_WhenSeptemberThirtieth_ShouldReturnSummerSemesterOfSameYear()
    {
        Semester result = semesterService.getOrCreateSemesterByDate(LocalDate.of(2027, 9, 30));

        assertThat(result.getCycle()).isEqualTo(Cycle.SOSE);
        assertThat(result.getYear()).isEqualTo(2027);
    }

    @Test
    void getOrCreateSemesterByDate_WhenOctoberFirst_ShouldReturnWinterSemesterOfSameYear()
    {
        Semester result = semesterService.getOrCreateSemesterByDate(LocalDate.of(2027, 10, 1));

        assertThat(result.getCycle()).isEqualTo(Cycle.WISE);
        assertThat(result.getYear()).isEqualTo(2027);
    }

    @Test
    void getOrCreateSemesterByDate_WhenJanuary_ShouldReturnWinterSemesterOfPreviousYear()
    {
        Semester result = semesterService.getOrCreateSemesterByDate(LocalDate.of(2028, 1, 15));

        assertThat(result.getCycle()).isEqualTo(Cycle.WISE);
        assertThat(result.getYear()).isEqualTo(2027);
        assertThat(result.getSemesterLabel()).isEqualTo("WiSe 2027/28");
    }

    @Test
    void getOrCreateSemesterByDate_WhenMarchThirtyFirst_ShouldReturnWinterSemesterOfPreviousYear()
    {
        Semester result = semesterService.getOrCreateSemesterByDate(LocalDate.of(2028, 3, 31));

        assertThat(result.getCycle()).isEqualTo(Cycle.WISE);
        assertThat(result.getYear()).isEqualTo(2027);
    }

    // ---------- Folgesemester ----------

    @Test
    void getOrCreateFollowingSemester_WhenSummer_ShouldReturnWinterOfSameYear()
    {
        Semester summer = semesterService.getOrCreate(Cycle.SOSE, 2027);

        Semester result = semesterService.getOrCreateFollowingSemester(summer);

        assertThat(result.getSemesterLabel()).isEqualTo("WiSe 2027/28");
    }

    @Test
    void getOrCreateFollowingSemester_WhenWinter_ShouldReturnSummerOfNextYear()
    {
        Semester winter = semesterService.getOrCreate(Cycle.WISE, 2027);

        Semester result = semesterService.getOrCreateFollowingSemester(winter);

        assertThat(result.getSemesterLabel()).isEqualTo("SoSe 2028");
    }

    // ---------- Kommende Semester ----------

    @Test
    void getOrCreateUpcoming_WhenSixRequested_ShouldReturnSixSemestersInOrder()
    {
        List<Semester> result = semesterService.getOrCreateUpcoming(LocalDate.of(2027, 11, 29), 6);

        assertThat(result).extracting(Semester::getSemesterLabel).containsExactly(
                "WiSe 2027/28", "SoSe 2028", "WiSe 2028/29", "SoSe 2029", "WiSe 2029/30", "SoSe 2030");
    }

    @Test
    void getOrCreateUpcoming_WhenCalledTwice_ShouldNotCreateDuplicates()
    {
        semesterService.getOrCreateUpcoming(LocalDate.of(2027, 11, 29), 6);
        semesterService.getOrCreateUpcoming(LocalDate.of(2027, 11, 29), 6);

        assertThat(semesterRepository.count()).isEqualTo(6L);
    }

    @Test
    void getOrCreateUpcoming_WhenCountIsZero_ShouldReturnEmptyListAndCreateNothing()
    {
        List<Semester> result = semesterService.getOrCreateUpcoming(LocalDate.of(2027, 11, 29), 0);

        assertThat(result).isEmpty();
        assertThat(semesterRepository.count()).isEqualTo(0L);
    }

    @Test
    void getOrCreateUpcomingSemestersFromNow_ShouldStartWithCurrentSemester()
    {
        List<Semester> result = semesterService.getOrCreateUpcomingSemestersFromNow(3);

        assertThat(result).hasSize(3);
        assertThat(result.get(0).getId()).isEqualTo(semesterService.getOrCreateCurrentSemester().getId());
    }

    @Test
    void findAll_ShouldReturnSemestersSortedByStartDate()
    {
        semesterService.getOrCreate(Cycle.WISE, 2028);
        semesterService.getOrCreate(Cycle.SOSE, 2027);

        assertThat(semesterService.findAll()).extracting(Semester::getSemesterLabel)
                .containsExactly("SoSe 2027", "WiSe 2028/29");
    }

    // ---------- Semester in einem Zeitraum ----------

    @Test
    void findSemestersFromTo_WhenFromBeforeTo_ShouldReturnSemestersInRangeSorted()
    {
        Semester from = semesterService.getOrCreate(Cycle.SOSE, 2027);
        semesterService.getOrCreate(Cycle.WISE, 2027);
        Semester to = semesterService.getOrCreate(Cycle.SOSE, 2028);
        semesterService.getOrCreate(Cycle.WISE, 2028); // ausserhalb, darf nicht enthalten sein

        assertThat(semesterService.findSemestersFromTo(from, to)).extracting(Semester::getSemesterLabel)
                .containsExactly("SoSe 2027", "WiSe 2027/28", "SoSe 2028");
    }

    @Test
    void findSemestersFromTo_WhenFromAfterTo_ShouldThrowIllegalArgument()
    {
        Semester earlier = semesterService.getOrCreate(Cycle.SOSE, 2027);
        Semester later = semesterService.getOrCreate(Cycle.WISE, 2027);

        // Vertauschte Reihenfolge ist ein Programmierfehler und soll auffallen statt still leer zu sein
        assertThatThrownBy(() -> semesterService.findSemestersFromTo(later, earlier))
                .isInstanceOf(IllegalArgumentException.class);
    }
}

