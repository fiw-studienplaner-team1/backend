package htw.team1.studyPlanner.config;

import htw.team1.studyPlanner.enrollment.repository.EnrollmentRepository;
import htw.team1.studyPlanner.enums.Cycle;
import htw.team1.studyPlanner.module.entity.StudyModule;
import htw.team1.studyPlanner.module.repository.ModuleRepository;
import htw.team1.studyPlanner.moduleoffering.repository.ModuleOfferingRepository;
import htw.team1.studyPlanner.moduleoffering.service.ModuleOfferingService;
import htw.team1.studyPlanner.semester.entity.Semester;
import htw.team1.studyPlanner.semester.repository.SemesterRepository;
import htw.team1.studyPlanner.semester.service.SemesterService;
import htw.team1.studyPlanner.semesterplan.repository.SemesterPlanRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

// Die Startvorbereitung ist in Tests abgeschaltet (studyplanner.startup-preparation.enabled=false),
// deshalb wird sie hier von Hand gebaut und aufgerufen.
@SpringBootTest
class StartupPreparationTest
{

    @Autowired
    private SemesterService semesterService;
    @Autowired
    private ModuleOfferingService moduleOfferingService;
    @Autowired
    private SemesterRepository semesterRepository;
    @Autowired
    private ModuleRepository moduleRepository;
    @Autowired
    private ModuleOfferingRepository moduleOfferingRepository;
    @Autowired
    private SemesterPlanRepository semesterPlanRepository;
    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @BeforeEach
    void setUp()
    {
        cleanUp();
    }

    @AfterEach
    void tearDown()
    {
        cleanUp();
    }

    // Reihenfolge wichtig: erst was auf andere Tabellen zeigt, dann das, worauf gezeigt wird
    private void cleanUp()
    {
        enrollmentRepository.deleteAll();
        semesterPlanRepository.deleteAll();
        moduleOfferingRepository.deleteAll();
        moduleRepository.deleteAll();
        semesterRepository.deleteAll();
    }

    @Test
    void prepare_ShouldCreateCurrentAndFiveFollowingSemestersWithOfferings()
    {
        StudyModule module = new StudyModule();
        module.setName("Wahlpflicht");
        module.setModuleNumber("T-SP1");
        module.setShortName("T-SP1");
        module.setEcts(5);
        module.setWeeklyHours(4);
        module.setCycle(Cycle.SONST);
        moduleRepository.save(module);

        new StartupPreparation(semesterService, moduleOfferingService).prepare();

        List<Semester> semesters = semesterService.findAll();
        assertThat(semesters).hasSize(6);
        assertThat(semesters.get(0).getId()).isEqualTo(semesterService.getOrCreateCurrentSemester().getId());
        // Modul ohne festen Turnus: in allen 6 Semestern angeboten
        assertThat(moduleOfferingRepository.count()).isEqualTo(6L);
    }

    @Test
    void prepare_WhenRunTwice_ShouldNotCreateDuplicates()
    {
        StartupPreparation preparation = new StartupPreparation(semesterService, moduleOfferingService);

        preparation.prepare();
        preparation.prepare();

        assertThat(semesterRepository.count()).isEqualTo(6L);
    }
}
