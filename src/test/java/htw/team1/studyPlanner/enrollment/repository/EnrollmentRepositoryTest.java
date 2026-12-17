package htw.team1.studyPlanner.enrollment.repository;

import htw.team1.studyPlanner.enums.Cycle;
import htw.team1.studyPlanner.enrollment.entity.Enrollment;
import htw.team1.studyPlanner.enums.Role;
import htw.team1.studyPlanner.moduleoffering.entity.ModuleOffering;
import htw.team1.studyPlanner.semester.entity.Semester;
import htw.team1.studyPlanner.semesterplan.entity.SemesterPlan;
import htw.team1.studyPlanner.module.entity.StudyModule;
import htw.team1.studyPlanner.semester.service.SemesterService;
import htw.team1.studyPlanner.moduleoffering.repository.ModuleOfferingRepository;
import htw.team1.studyPlanner.module.repository.ModuleRepository;
import htw.team1.studyPlanner.semesterplan.repository.SemesterPlanRepository;
import htw.team1.studyPlanner.user.entity.User;
import htw.team1.studyPlanner.user.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class EnrollmentRepositoryTest
{


    @Autowired
    private EnrollmentRepository enrollmentRepository;
    @Autowired
    private ModuleOfferingRepository moduleOfferingRepository;
    @Autowired
    private ModuleRepository moduleRepository;
    @Autowired
    private SemesterService semesterService;
    @Autowired
    private SemesterPlanRepository semesterplanRepository;
    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        enrollmentRepository.deleteAll();
        semesterplanRepository.deleteAll();
        moduleOfferingRepository.deleteAll();
    }

    @AfterEach
    void tearDown() {
        enrollmentRepository.deleteAll();
        semesterplanRepository.deleteAll();
        moduleOfferingRepository.deleteAll();
        moduleRepository.deleteAll();
    }



    @Test
    void findBySemesterPlanId_ShouldReturnOnlyEnrollmentsOfThisPlan() {
        // Arrange: Semester
        Semester semester = semesterService.getOrCreate(Cycle.WISE, 2029);

        // Erstes Modul + Angebot
        StudyModule module = new StudyModule();
        module.setName("Testmodul");
        module.setModuleNumber("C1");
        module.setShortName("C1");
        module.setRecommendedSemester(1);
        module.setEcts(5);
        module.setWeeklyHours(4);
        moduleRepository.save(module);

        ModuleOffering offering = new ModuleOffering();
        offering.setModule(module);
        offering.setSemester(semester);
        moduleOfferingRepository.save(offering);

        // Zweites Modul + Angebot
        StudyModule module2 = new StudyModule();
        module2.setName("Testmodul 2");
        module2.setModuleNumber("C2");
        module2.setShortName("C2");
        module2.setRecommendedSemester(1);
        module2.setEcts(5);
        module2.setWeeklyHours(4);
        moduleRepository.save(module2);

        ModuleOffering offering2 = new ModuleOffering();
        offering2.setModule(module2);
        offering2.setSemester(semester);
        moduleOfferingRepository.save(offering2);

        // Zwei Semesterplaene (verschiedene Studentinnen, wegen UniqueConstraint)
        User user1 = userRepository.saveAndFlush(new User(
                "enrollment-1-" + java.util.UUID.randomUUID() + "@example.com", "Studentin 1", "password-hash", Set.of(Role.STUDENT)));
        User user2 = userRepository.saveAndFlush(new User(
                "enrollment-2-" + java.util.UUID.randomUUID() + "@example.com", "Studentin 2", "password-hash", Set.of(Role.STUDENT)));
        SemesterPlan plan1 = new SemesterPlan();
        plan1.setUser(user1);
        plan1.setSemester(semester);
        semesterplanRepository.save(plan1);

        SemesterPlan plan2 = new SemesterPlan();
        plan2.setUser(user2);
        plan2.setSemester(semester);
        semesterplanRepository.save(plan2);


        // Plan 1: zwei Belegungen
        Enrollment b1 = new Enrollment();
        b1.setSemesterPlan(plan1);
        b1.setModuleOffering(offering);
        enrollmentRepository.save(b1);

        Enrollment b2 = new Enrollment();
        b2.setSemesterPlan(plan1);
        b2.setModuleOffering(offering2);
        enrollmentRepository.save(b2);

        // Plan 2: eine Belegung (darf NICHT im Ergebnis auftauchen)
        Enrollment b3 = new Enrollment();
        b3.setSemesterPlan(plan2);
        b3.setModuleOffering(offering);
        enrollmentRepository.save(b3);

        // Act
        List<Enrollment> result = enrollmentRepository.findBySemesterPlanId(plan1.getId());

        // Assert
        assertThat(result).hasSize(2);


    }
}
