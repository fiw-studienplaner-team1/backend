package htw.team1.studyPlanner.student.controller;

import htw.team1.studyPlanner.enums.Role;
import htw.team1.studyPlanner.enums.StudyMode;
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

import static org.hamcrest.Matchers.nullValue;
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

    // ---------- GET /students/me ----------

    @Test
    void getStudentProfile_WhenStudentIsLoggedIn_ShouldReturnProfileData() throws Exception
    {
        User user = JwtTestSupport.createUser(userRepository);
        Semester currentSemester = semesterService.getOrCreateCurrentSemester();
        Student student = new Student(user, currentSemester);
        student.setStudyMode(StudyMode.TEILZEIT);
        studentRepository.saveAndFlush(student);

        JwtTestSupport.mockMvcAsUser(context, jwtUtil, user.getId())
                .perform(get("/students/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value(user.getUsername()))
                .andExpect(jsonPath("$.emailAddress").value(user.getEmailAddress()))
                .andExpect(jsonPath("$.matriculationSemesterLabel").value(currentSemester.getSemesterLabel()))
                .andExpect(jsonPath("$.semesterOfStudy").value(1))
                .andExpect(jsonPath("$.standardPeriod").value(6))
                .andExpect(jsonPath("$.studyMode").value("TEILZEIT"))
                // Genau diese sechs Felder: weder Passwort noch interne IDs duerfen dazukommen
                .andExpect(jsonPath("$.length()").value(6));
    }

    @Test
    void getStudentProfile_WhenSeveralStudentsExist_ShouldReturnOnlyOwnData() throws Exception
    {
        Semester currentSemester = semesterService.getOrCreateCurrentSemester();
        User anna = JwtTestSupport.createUser(userRepository);
        User berta = JwtTestSupport.createUser(userRepository);
        studentRepository.saveAndFlush(new Student(anna, currentSemester));
        studentRepository.saveAndFlush(new Student(berta, currentSemester));

        // Gleiche Adresse, aber jede bekommt die Daten zu ihrem eigenen Token
        JwtTestSupport.mockMvcAsUser(context, jwtUtil, anna.getId())
                .perform(get("/students/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.emailAddress").value(anna.getEmailAddress()));
        JwtTestSupport.mockMvcAsUser(context, jwtUtil, berta.getId())
                .perform(get("/students/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.emailAddress").value(berta.getEmailAddress()));
    }

    @Test
    void getStudentProfile_WhenStudyModeIsMissing_ShouldReturnNullStudyMode() throws Exception
    {
        // Aeltere Konten haben keine Studienform gespeichert
        User user = JwtTestSupport.createUser(userRepository);
        studentRepository.saveAndFlush(new Student(user, semesterService.getOrCreateCurrentSemester()));

        JwtTestSupport.mockMvcAsUser(context, jwtUtil, user.getId())
                .perform(get("/students/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studyMode").value(nullValue()));
    }

    @Test
    void getStudentProfile_WithoutToken_ShouldReturnUnauthorized() throws Exception
    {
        mockMvc.perform(get("/students/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getStudentProfile_WhenAccountHasNoStudentProfile_ShouldReturnNotFound() throws Exception
    {
        // Lehrende haben keinen Eintrag in students
        User lecturer = JwtTestSupport.createUser(userRepository, Set.of(Role.LECTURER));

        JwtTestSupport.mockMvcAsUser(context, jwtUtil, lecturer.getId())
                .perform(get("/students/me"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Fuer dieses Konto gibt es kein Studierendenprofil."));
    }
}
