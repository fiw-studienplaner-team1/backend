package htw.team1.studyPlanner.student.controller;

import htw.team1.studyPlanner.enums.Role;
import htw.team1.studyPlanner.security.JwtUtil;
import htw.team1.studyPlanner.semester.entity.Semester;
import htw.team1.studyPlanner.semester.service.SemesterService;
import htw.team1.studyPlanner.student.entity.Student;
import htw.team1.studyPlanner.student.repository.StudentRepository;
import htw.team1.studyPlanner.support.JwtTestSupport;
import htw.team1.studyPlanner.user.entity.User;
import htw.team1.studyPlanner.user.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.context.WebApplicationContext;

import java.util.Set;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class StudentControllerTest
{
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private StudentRepository studentRepository;
    @Autowired
    private SemesterService semesterService;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private WebApplicationContext context;

    // Studierendenprofile zeigen auf ihr Startsemester. Bleiben sie liegen, schlaegt
    // semesterRepository.deleteAll() in anderen Testklassen fehl (je nach Testreihenfolge/OS).
    @AfterEach
    void tearDown()
    {
        studentRepository.deleteAll();
    }

    @Test
    void getSemesterOfStudy_WhenStudentStartsInCurrentSemester_ShouldReturn1And6() throws Exception
    {
        // Start im aktuellen Semester -> immer 1. Fachsemester, egal an welchem Tag der Test laeuft
        User user = JwtTestSupport.createUser(userRepository);
        Semester currentSemester = semesterService.getOrCreateCurrentSemester();
        studentRepository.saveAndFlush(new Student(user, currentSemester));

        JwtTestSupport.mockMvcAsUser(context, jwtUtil, user.getId())
                .perform(get("/students/me/semester-of-study"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.semesterOfStudy").value(1))
                .andExpect(jsonPath("$.standardPeriod").value(6));
    }

    @Test
    void getSemesterOfStudy_WithoutToken_ShouldReturnUnauthorized() throws Exception
    {
        mockMvc.perform(get("/students/me/semester-of-study"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getSemesterOfStudy_WhenAccountHasNoStudentProfile_ShouldReturnNotFound() throws Exception
    {
        // Lehrende haben keinen Eintrag in students
        User lecturer = JwtTestSupport.createUser(userRepository, Set.of(Role.LECTURER));

        JwtTestSupport.mockMvcAsUser(context, jwtUtil, lecturer.getId())
                .perform(get("/students/me/semester-of-study"))
                .andExpect(status().isNotFound());
    }
}
