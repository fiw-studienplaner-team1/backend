package htw.team1.studyPlanner.moduleoffering.service;

import htw.team1.studyPlanner.enrollment.repository.EnrollmentRepository;
import htw.team1.studyPlanner.enums.Cycle;
import htw.team1.studyPlanner.module.entity.StudyModule;
import htw.team1.studyPlanner.module.repository.ModuleRepository;
import htw.team1.studyPlanner.moduleoffering.entity.ModuleOffering;
import htw.team1.studyPlanner.moduleoffering.repository.ModuleOfferingRepository;
import htw.team1.studyPlanner.semester.entity.Semester;
import htw.team1.studyPlanner.semester.service.SemesterService;
import htw.team1.studyPlanner.semesterplan.repository.SemesterPlanRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class ModuleOfferingServiceTest
{

    @Autowired
    private ModuleOfferingService moduleOfferingService;
    @Autowired
    private SemesterService semesterService;
    @Autowired
    private ModuleRepository moduleRepository;
    @Autowired
    private ModuleOfferingRepository moduleOfferingRepository;
    @Autowired
    private SemesterPlanRepository semesterPlanRepository;
    @Autowired
    private EnrollmentRepository enrollmentRepository;

    private Semester winter;
    private StudyModule winterModule;
    private StudyModule summerModule;
    private StudyModule otherModule;
    private StudyModule moduleWithoutCycle;

    @BeforeEach
    void setUp()
    {
        cleanUp();
        winter = semesterService.getOrCreate(Cycle.WISE, 2031);
        winterModule = saveModule("WiSe-Modul", "T-W1", Cycle.WISE);
        summerModule = saveModule("SoSe-Modul", "T-S1", Cycle.SOSE);
        otherModule = saveModule("Wahlpflicht", "T-X1", Cycle.SONST);
        moduleWithoutCycle = saveModule("Ohne Turnus", "T-N1", null);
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
    }

    // moduleNumber eindeutig setzen (wird mit Branch 166 NOT NULL UNIQUE)
    private StudyModule saveModule(String name, String moduleNumber, Cycle cycle)
    {
        StudyModule module = new StudyModule();
        module.setName(name);
        module.setModuleNumber(moduleNumber);
        module.setShortName(moduleNumber);
        module.setRecommendedSemester(1);
        module.setEcts(5);
        module.setWeeklyHours(4);
        module.setCycle(cycle);
        return moduleRepository.save(module);
    }

    private boolean isOffered(StudyModule module, Semester semester)
    {
        return moduleOfferingRepository.findByModuleIdAndSemesterId(module.getId(), semester.getId()).isPresent();
    }

    @Test
    void ensureOfferings_WhenWinterSemester_ShouldOfferWinterSonstAndNullButNotSummer()
    {
        int created = moduleOfferingService.ensureOfferings(winter);

        assertThat(created).isEqualTo(3);
        assertThat(isOffered(winterModule, winter)).isTrue();
        assertThat(isOffered(otherModule, winter)).isTrue();
        // SONST und null werden gleich behandelt: beide in jedem Semester angeboten
        assertThat(isOffered(moduleWithoutCycle, winter)).isTrue();
        assertThat(isOffered(summerModule, winter)).isFalse();
    }

    @Test
    void ensureOfferings_WhenCalledTwice_ShouldNotCreateDuplicates()
    {
        moduleOfferingService.ensureOfferings(winter);

        int createdSecondTime = moduleOfferingService.ensureOfferings(winter);

        assertThat(createdSecondTime).isEqualTo(0);
        assertThat(moduleOfferingRepository.findBySemesterId(winter.getId())).hasSize(3);
    }

    @Test
    void ensureOfferings_WhenOfferingAlreadyExists_ShouldKeepItUnchanged()
    {
        ModuleOffering existing = new ModuleOffering();
        existing.setModule(winterModule);
        existing.setSemester(winter);
        existing.setExamType("Klausur");
        existing = moduleOfferingRepository.save(existing);

        int created = moduleOfferingService.ensureOfferings(winter);

        assertThat(created).isEqualTo(2);
        ModuleOffering afterwards = moduleOfferingRepository
                .findByModuleIdAndSemesterId(winterModule.getId(), winter.getId()).orElseThrow();
        assertThat(afterwards.getId()).isEqualTo(existing.getId());
        assertThat(afterwards.getExamType()).isEqualTo("Klausur");
    }
}
