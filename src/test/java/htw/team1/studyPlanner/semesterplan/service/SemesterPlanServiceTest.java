package htw.team1.studyPlanner.semesterplan.service;

import htw.team1.studyPlanner.enums.Cycle;
import htw.team1.studyPlanner.exception.ResourceNotFoundException;
import htw.team1.studyPlanner.semester.service.SemesterService;
import htw.team1.studyPlanner.semesterplan.entity.SemesterPlan;
import htw.team1.studyPlanner.semesterplan.repository.SemesterPlanRepository;
import htw.team1.studyPlanner.user.entity.User;
import htw.team1.studyPlanner.user.repository.UserRepository;
import htw.team1.studyPlanner.support.JwtTestSupport;
import htw.team1.studyPlanner.enrollment.repository.EnrollmentRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class SemesterPlanServiceTest
{
    @Autowired
    private SemesterPlanService semesterPlanService;
    @Autowired
    private SemesterPlanRepository semesterPlanRepository;
    @Autowired
    private EnrollmentRepository enrollmentRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private SemesterService semesterService;

    private User userA;
    private User userB;

    @BeforeEach
    void setUp()
    {
        enrollmentRepository.deleteAll();
        semesterPlanRepository.deleteAll();
        userA = JwtTestSupport.createUser(userRepository);
        userB = JwtTestSupport.createUser(userRepository);
    }

    // Aufraeumen, damit keine Semesterplaene fuer nachfolgende Testklassen uebrig bleiben
    @AfterEach
    void tearDown()
    {
        enrollmentRepository.deleteAll();
        semesterPlanRepository.deleteAll();
    }

    @Test
    void getSemesterPlans_ShouldReturnOnlyPlansOwnedByRequestedUser()
    {
        var semester = semesterService.getOrCreate(Cycle.WISE, 2042);
        SemesterPlan planA = createPlan(userA, semester);
        createPlan(userB, semester);

        assertThat(semesterPlanService.getSemesterPlans(userA.getId()))
                .extracting("id")
                .containsExactly(planA.getId());
    }

    @Test
    void deleteSemesterPlan_WhenPlanBelongsToAnotherUser_ShouldReturnNotFoundAndKeepPlan()
    {
        var semester = semesterService.getOrCreate(Cycle.SOSE, 2042);
        SemesterPlan planB = createPlan(userB, semester);

        assertThatThrownBy(() -> semesterPlanService.deleteSemesterPlan(userA.getId(), planB.getId()))
                .isInstanceOf(ResourceNotFoundException.class);
        assertThat(semesterPlanRepository.findById(planB.getId())).isPresent();
    }

    private SemesterPlan createPlan(User user, htw.team1.studyPlanner.semester.entity.Semester semester)
    {
        SemesterPlan plan = new SemesterPlan();
        plan.setUser(user);
        plan.setSemester(semester);
        return semesterPlanRepository.save(plan);
    }
}