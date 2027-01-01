package htw.team1.studyPlanner.auth.controller;

import com.jayway.jsonpath.JsonPath;
import htw.team1.studyPlanner.enums.Cycle;
import htw.team1.studyPlanner.enums.Role;
import htw.team1.studyPlanner.enums.StudyMode;
import htw.team1.studyPlanner.security.JwtUtil;
import htw.team1.studyPlanner.student.repository.StudentRepository;
import htw.team1.studyPlanner.user.entity.User;
import htw.team1.studyPlanner.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.emptyString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AuthControllerTest
{
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private StudentRepository studentRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private JwtUtil jwtUtil;

    @Test
    void register_WhenRequestIsValid_ShouldCreateUnverifiedUserAndStudentWithoutToken() throws Exception
    {
        String email = "register-" + java.util.UUID.randomUUID() + "@example.com";

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody(email, "student123", "student123")))
                .andExpect(status().isCreated())
                .andExpect(content().string(""));

        User user = userRepository.findByEmailAddress(email).orElseThrow();
        assertThat(user.getEmailVerifiedAt()).isNull();
        assertThat(passwordEncoder.matches("student123", user.getPassword())).isTrue();
        assertThat(user.getRoles()).containsExactly(Role.STUDENT);
        assertThat(studentRepository.findById(user.getId())).isPresent();
        assertThat(studentRepository.findById(user.getId()).orElseThrow()
                .getMatriculationSemester().getCycle()).isEqualTo(Cycle.WISE);
        assertThat(studentRepository.findById(user.getId()).orElseThrow()
                .getStudyMode()).isEqualTo(StudyMode.VOLLZEIT);
    }

    @Test
    void register_WhenStudyModeIsTeilzeit_ShouldSaveStudyMode() throws Exception
    {
        // Bewusst TEILZEIT: Wuerde immer VOLLZEIT gespeichert, faellt das hier auf
        String email = "teilzeit-" + java.util.UUID.randomUUID() + "@example.com";

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody(email, "student123", "student123", "WISE", 2020, "TEILZEIT")))
                .andExpect(status().isCreated());

        User user = userRepository.findByEmailAddress(email).orElseThrow();
        assertThat(studentRepository.findById(user.getId()).orElseThrow()
                .getStudyMode()).isEqualTo(StudyMode.TEILZEIT);
    }

    @Test
    void register_WhenStudyModeIsMissing_ShouldReturnBadRequest() throws Exception
    {
        String email = "ohne-studienform-" + java.util.UUID.randomUUID() + "@example.com";

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody(email, "student123", "student123", "WISE", 2020, null)))
                .andExpect(status().isBadRequest());

        // Bei 400 darf kein Konto angelegt worden sein
        assertThat(userRepository.findByEmailAddress(email)).isEmpty();
    }

    @Test
    void register_WhenEmailAlreadyExists_ShouldReturnConflict() throws Exception
    {
        String email = "duplicate-" + java.util.UUID.randomUUID() + "@example.com";
        userRepository.saveAndFlush(new User(email, "Existing", passwordEncoder.encode("student123"), Set.of(Role.STUDENT)));

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody(email, "student123", "student123")))
                .andExpect(status().isConflict());
    }

    @Test
    void register_WhenPasswordsDoNotMatch_ShouldReturnBadRequest() throws Exception
    {
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody("mismatch@example.com", "student123", "different123")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void register_WhenPasswordIsTooShort_ShouldReturnBadRequest() throws Exception
    {
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody("short-" + java.util.UUID.randomUUID() + "@example.com", "abc", "abc")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void register_WhenPasswordIsTooLong_ShouldReturnBadRequest() throws Exception
    {
        String tooLong = "a".repeat(65);
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody("long-" + java.util.UUID.randomUUID() + "@example.com",
                                tooLong, tooLong)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void register_WhenRequiredFieldsAreMissing_ShouldReturnBadRequest() throws Exception
    {
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void register_WhenFieldsAreBlank_ShouldReturnBadRequest() throws Exception
    {
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\" \",\"matriculationCycle\":\"WISE\",\"studyMode\":\"VOLLZEIT\","
                                + "\"matriculationYear\":2032,\"email\":\" \","
                                + "\"password\":\"\",\"passwordRepeat\":\"\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void register_WhenEmailIsInvalid_ShouldReturnBadRequest() throws Exception
    {
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody("not-an-email", "student123", "student123")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void register_WhenEmailHasNoDomainEnding_ShouldReturnBadRequest() throws Exception
    {
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody("anna@htw", "student123", "student123")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void register_WhenEmailDiffersOnlyInCase_ShouldReturnConflict() throws Exception
    {
        String base = "case-" + java.util.UUID.randomUUID();

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody(base + "@example.com", "student123", "student123")))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody(base.toUpperCase() + "@EXAMPLE.COM", "student123", "student123")))
                .andExpect(status().isConflict());
    }

    @Test
    void login_WhenEmailHasDifferentCase_ShouldReturnToken() throws Exception
    {
        String base = "login-case-" + java.util.UUID.randomUUID();
        User user = new User(base + "@example.com", "Studentin",
                passwordEncoder.encode("student123"), Set.of(Role.STUDENT));
        user.setEmailVerifiedAt(LocalDateTime.now());
        userRepository.saveAndFlush(user);

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + base.toUpperCase() + "@EXAMPLE.COM\",\"password\":\"student123\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void login_WhenCredentialsAreValid_ShouldReturnTokenAndSetLastLogin() throws Exception
    {
        String email = "login-" + java.util.UUID.randomUUID() + "@example.com";
        User user = new User(email, "Login Studentin", passwordEncoder.encode("student123"), Set.of(Role.STUDENT));
        user.setEmailVerifiedAt(LocalDateTime.now());
        userRepository.saveAndFlush(user);
        LocalDateTime beforeLogin = LocalDateTime.now();

        String response = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"student123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", not(emptyString())))
                .andReturn().getResponse().getContentAsString();

        User loggedInUser = userRepository.findById(user.getId()).orElseThrow();
        assertThat(loggedInUser.getLastLogin()).isNotNull().isAfterOrEqualTo(beforeLogin);
        String token = JsonPath.read(response, "$.token");
        assertThat(jwtUtil.extractUserId(token)).isEqualTo(user.getId());
    }

    @Test
    void login_WhenRequiredFieldsAreMissing_ShouldReturnBadRequest() throws Exception
    {
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void login_WhenPasswordIsWrong_ShouldReturnUnauthorized() throws Exception
    {
        String email = "wrong-password-" + java.util.UUID.randomUUID() + "@example.com";
        userRepository.saveAndFlush(new User(email, "Studentin", passwordEncoder.encode("student123"), Set.of(Role.STUDENT)));

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"wrong-pass\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void login_WhenEmailIsUnknown_ShouldReturnUnauthorized() throws Exception
    {
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"unknown@example.com\",\"password\":\"student123\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void login_WhenUserIsArchived_ShouldReturnUnauthorized() throws Exception
    {
        String email = "archived-login-" + java.util.UUID.randomUUID() + "@example.com";
        User user = new User(email, "Archived Studentin", passwordEncoder.encode("student123"), Set.of(Role.STUDENT));
        user.setArchivedAt(LocalDateTime.now());
        userRepository.saveAndFlush(user);

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"student123\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void register_WhenYearIsAbsurd_ShouldReturnBadRequest() throws Exception
    {
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody("year-" + java.util.UUID.randomUUID() + "@example.com",
                                "student123", "student123", "WISE", 99999)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void register_WhenSemesterIsInTheFuture_ShouldReturnBadRequest() throws Exception
    {
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody("future-" + java.util.UUID.randomUUID() + "@example.com",
                                "student123", "student123", "WISE", java.time.Year.now().getValue() + 1)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void register_WhenCycleIsSonst_ShouldReturnBadRequest() throws Exception
    {
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody("sonst-" + java.util.UUID.randomUUID() + "@example.com",
                                "student123", "student123", "SONST", 2020)))
                .andExpect(status().isBadRequest());
    }

    private static String registerBody(String email, String password, String repeatedPassword)
    {
        return registerBody(email, password, repeatedPassword, "WISE", 2020);
    }

    private static String registerBody(String email, String password, String repeatedPassword,
                                       String cycle, int year)
    {
        return registerBody(email, password, repeatedPassword, cycle, year, "VOLLZEIT");
    }

    // studyMode null -> Feld fehlt ganz im JSON (fuer den Test "Pflichtfeld fehlt")
    private static String registerBody(String email, String password, String repeatedPassword,
                                       String cycle, int year, String studyMode)
    {
        String studyModeField = studyMode == null ? "" : "\"studyMode\":\"" + studyMode + "\",";
        return "{\"username\":\"Test Studentin\",\"matriculationCycle\":\"" + cycle + "\"," + studyModeField
                + "\"matriculationYear\":" + year + ",\"email\":\"" + email + "\","
                + "\"password\":\"" + password + "\",\"passwordRepeat\":\"" + repeatedPassword + "\"}";
    }
}