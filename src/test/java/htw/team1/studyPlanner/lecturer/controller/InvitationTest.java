package htw.team1.studyPlanner.lecturer.controller;

import htw.team1.studyPlanner.auth.entity.InvitationToken;
import htw.team1.studyPlanner.auth.repository.InvitationTokenRepository;
import htw.team1.studyPlanner.enums.Role;
import htw.team1.studyPlanner.lecturer.entity.Lecturer;
import htw.team1.studyPlanner.lecturer.repository.LecturerRepository;
import htw.team1.studyPlanner.security.JwtUtil;
import htw.team1.studyPlanner.support.JwtTestSupport;
import htw.team1.studyPlanner.user.entity.User;
import htw.team1.studyPlanner.user.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.emptyString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.after;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Lehrendenkonto anlegen, einladen und Einladung annehmen.
// Bewusst ohne @Transactional: Die Mail geht erst nach dem Commit raus, und den gaebe es sonst nicht.
// Deshalb raeumt cleanUp() die Daten selbst auf.
@SpringBootTest
@AutoConfigureMockMvc
class InvitationTest
{
    private static final String EMAIL = "einladung@example.com";
    private static final String PASSWORD = "lehrende123";
    private static final Pattern LINK = Pattern.compile("http://localhost:4200/accept-invitation\\?token=([\\w-]+)");
    // Der Versand laeuft im Hintergrund, die Tests warten hoechstens so lange darauf
    private static final int MAIL_TIMEOUT_MS = 5000;
    // So lange warten Tests, die pruefen, dass KEINE weitere Mail kommt
    private static final int NO_MAIL_WAIT_MS = 300;

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private WebApplicationContext context;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private LecturerRepository lecturerRepository;
    @Autowired
    private InvitationTokenRepository tokenRepository;
    @MockitoBean
    private JavaMailSender mailSender;

    private MockMvc admin;

    @BeforeEach
    void setUp()
    {
        admin = mockMvcWithRole(Role.ADMIN);
    }

    @AfterEach
    void cleanUp()
    {
        tokenRepository.deleteAll();
        lecturerRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void create_ShouldSaveInvitedLecturer() throws Exception
    {
        create("\"title\":\" Prof. Dr. \",\"firstName\":\" Anna \",\"lastName\":\"Muster\",\"email\":\"Einladung@Example.com\"")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Prof. Dr."))
                .andExpect(jsonPath("$.username").value("Anna Muster"))
                .andExpect(jsonPath("$.email").value(EMAIL))
                .andExpect(jsonPath("$.roles", contains("LECTURER")))
                .andExpect(jsonPath("$.status").value("INVITED"));
        sentMails(1);

        Lecturer lecturer = lecturerRepository.findById(user().getId()).orElseThrow();
        assertThat(lecturer.getTitle()).isEqualTo("Prof. Dr.");
        assertThat(lecturer.getFirstName()).isEqualTo("Anna");
        assertThat(lecturer.getLastName()).isEqualTo("Muster");
        assertThat(user().getRoles()).containsExactly(Role.LECTURER);
        assertThat(user().getEmailVerifiedAt()).isNull();
    }

    @Test
    void create_WithAdminRoleAndBlankTitle_ShouldSaveBothRolesAndNoTitle() throws Exception
    {
        create(person() + ",\"title\":\" \",\"additionalRoles\":[\"ADMIN\"]")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").isEmpty())
                .andExpect(jsonPath("$.roles", contains("LECTURER", "ADMIN")));
        sentMails(1);

        assertThat(user().getRoles()).containsExactlyInAnyOrder(Role.LECTURER, Role.ADMIN);
    }

    @ParameterizedTest
    @ValueSource(strings = {"[\"STUDENT\"]", "[\"ADMIN\",\"STUDENT\"]", "[null]", "[\"UNBEKANNT\"]"})
    void create_WithForbiddenRole_ShouldReturnBadRequest(String roles) throws Exception
    {
        create(person() + ",\"additionalRoles\":" + roles).andExpect(status().isBadRequest());

        assertThat(userRepository.findByEmailAddress(EMAIL)).isEmpty();
    }

    @Test
    void create_WhenRequiredFieldsAreMissing_ShouldNameEveryField() throws Exception
    {
        create("\"title\":\"Prof.\"")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("firstName: ")))
                .andExpect(jsonPath("$.message", containsString("lastName: ")))
                .andExpect(jsonPath("$.message", containsString("email: ")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"keine-adresse", "anna@localhost", "a b@example.com"})
    void create_WhenEmailIsInvalid_ShouldReturnBadRequest(String email) throws Exception
    {
        create("\"firstName\":\"Anna\",\"lastName\":\"Muster\",\"email\":\"" + email + "\"")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("email: ")));
    }

    @Test
    void create_WhenEmailExists_ShouldReturnConflictWithoutSecondAccountOrMail() throws Exception
    {
        invite();
        long accounts = userRepository.count();

        create("\"firstName\":\"Andere\",\"lastName\":\"Person\",\"email\":\"" + EMAIL.toUpperCase() + "\"")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", containsString("E-Mail-Adresse")));

        assertThat(userRepository.count()).isEqualTo(accounts);
        assertNoFurtherMail(1);
    }

    @Test
    void create_ShouldSendMailWithLinkAndStoreOnlyHash() throws Exception
    {
        create(person()).andExpect(status().isCreated());

        SimpleMailMessage mail = sentMails(1).getFirst();
        assertThat(mail.getTo()).containsExactly(EMAIL);
        assertThat(mail.getText()).contains("Anna Muster").contains("7 Tage");
        assertThat(savedToken().getTokenHash()).isNotEqualTo(tokenFrom(mail));
        assertThat(savedToken().getExpiresAt())
                .isBetween(LocalDateTime.now().plusDays(7).minusMinutes(1), LocalDateTime.now().plusDays(7));
    }

    @Test
    void create_WhenMailServerFails_ShouldKeepAccount() throws Exception
    {
        doThrow(new MailSendException("Mailserver nicht erreichbar")).when(mailSender).send(any(SimpleMailMessage.class));

        invite();

        assertThat(userRepository.findByEmailAddress(EMAIL)).isPresent();
    }

    @Test
    void accept_ShouldSetPasswordActivateAccountAndAllowLogin() throws Exception
    {
        String token = invite();
        expectStatusInList("INVITED");
        login(PASSWORD).andExpect(status().isUnauthorized());

        accept(token).andExpect(status().isNoContent());

        expectStatusInList("ACTIVE");
        login(PASSWORD).andExpect(status().isOk()).andExpect(jsonPath("$.token", not(emptyString())));
    }

    @Test
    void accept_WhenLinkIsAlreadyUsed_ShouldReturnConflictAndKeepPassword() throws Exception
    {
        String token = invite();
        accept(token).andExpect(status().isNoContent());

        accept(token, "anderes123", "anderes123").andExpect(status().isConflict());

        login(PASSWORD).andExpect(status().isOk());
    }

    @Test
    void accept_WhenLinkJustExpired_ShouldReturnGoneAndStayInvited() throws Exception
    {
        String token = invite();
        setExpiry(LocalDateTime.now().minusSeconds(1));

        accept(token).andExpect(status().isGone())
                .andExpect(jsonPath("$.message", containsString("abgelaufen")));

        expectStatusInList("INVITED");
        login(PASSWORD).andExpect(status().isUnauthorized());
    }

    @Test
    void accept_WhenLinkIsJustBeforeExpiry_ShouldStillSucceed() throws Exception
    {
        String token = invite();
        setExpiry(LocalDateTime.now().plusSeconds(5));

        accept(token).andExpect(status().isNoContent());
    }

    @Test
    void accept_WhenLinkIsWrong_ShouldReturnNotFound() throws Exception
    {
        invite();

        accept("falsches-token").andExpect(status().isNotFound());
    }

    @Test
    void accept_WhenAccountIsArchived_ShouldReturnNotFound() throws Exception
    {
        String token = invite();
        archive();

        accept(token).andExpect(status().isNotFound());
    }

    @Test
    void accept_WhenPasswordIsInvalid_ShouldReturnBadRequestAndKeepLinkUsable() throws Exception
    {
        String token = invite();

        accept(token, "kurz", "kurz").andExpect(status().isBadRequest());
        accept(token, PASSWORD, "anders123").andExpect(status().isBadRequest());
        // 40 Zeichen, aber mehr als 72 Bytes
        accept(token, "ä".repeat(40), "ä".repeat(40)).andExpect(status().isBadRequest());
        postJson(mockMvc, "/auth/accept-invitation", "{\"token\":\"" + token + "\",\"passwordRepeat\":\"x\"}")
                .andExpect(status().isBadRequest());

        accept(token).andExpect(status().isNoContent());
    }

    @Test
    void resend_WhenLinkExpired_ShouldSendNewLinkAndInvalidateOldOne() throws Exception
    {
        String oldToken = invite();
        setExpiry(LocalDateTime.now().minusDays(1));

        resend(user().getId()).andExpect(status().isNoContent());

        String newToken = tokenFrom(sentMails(2).getLast());
        assertThat(newToken).isNotEqualTo(oldToken);
        accept(oldToken).andExpect(status().isNotFound());
        accept(newToken).andExpect(status().isNoContent());
    }

    @Test
    void resend_WhenAlreadyAccepted_ShouldReturnConflictWithoutMail() throws Exception
    {
        accept(invite()).andExpect(status().isNoContent());

        resend(user().getId()).andExpect(status().isConflict());

        assertNoFurtherMail(1);
    }

    @Test
    void resend_WhenAccountIsArchived_ShouldReturnConflictWithoutMail() throws Exception
    {
        invite();
        archive();

        resend(user().getId()).andExpect(status().isConflict());

        assertNoFurtherMail(1);
    }

    @Test
    void resend_WhenAccountWasNotInvited_ShouldReturnNotFound() throws Exception
    {
        User student = JwtTestSupport.createUser(userRepository);

        resend(student.getId()).andExpect(status().isNotFound());
    }

    // Sonst liesse sich das Konto bestaetigen, ohne dass ein Passwort festgelegt wurde
    @Test
    void resendVerification_WhenInvited_ShouldNotSendVerificationMail() throws Exception
    {
        invite();

        postJson(mockMvc, "/auth/resend-verification", "{\"email\":\"" + EMAIL + "\"}")
                .andExpect(status().isNoContent());

        assertNoFurtherMail(1);
    }

    @ParameterizedTest
    @EnumSource(value = Role.class, names = {"STUDENT", "LECTURER"})
    void adminEndpoints_WithoutAdminRole_ShouldReturnForbidden(Role role) throws Exception
    {
        MockMvc other = mockMvcWithRole(role);

        postJson(other, "/admin/lecturers", "{" + person() + "}").andExpect(status().isForbidden());
        other.perform(post("/admin/lecturers/1/invitation")).andExpect(status().isForbidden());

        assertThat(userRepository.findByEmailAddress(EMAIL)).isEmpty();
    }

    @Test
    void adminEndpoints_WithoutToken_ShouldReturnUnauthorized() throws Exception
    {
        postJson(mockMvc, "/admin/lecturers", "{" + person() + "}").andExpect(status().isUnauthorized());
        mockMvc.perform(post("/admin/lecturers/1/invitation")).andExpect(status().isUnauthorized());
    }

    private static String person()
    {
        return "\"firstName\":\"Anna\",\"lastName\":\"Muster\",\"email\":\"" + EMAIL + "\"";
    }

    // Legt das Konto an, wartet auf die Mail und liefert das Token aus dem Link
    private String invite() throws Exception
    {
        create(person()).andExpect(status().isCreated());
        return tokenFrom(sentMails(1).getFirst());
    }

    private ResultActions create(String fields) throws Exception
    {
        return postJson(admin, "/admin/lecturers", "{" + fields + "}");
    }

    private ResultActions resend(Long userId) throws Exception
    {
        return admin.perform(post("/admin/lecturers/" + userId + "/invitation"));
    }

    private ResultActions accept(String token) throws Exception
    {
        return accept(token, PASSWORD, PASSWORD);
    }

    private ResultActions accept(String token, String password, String passwordRepeat) throws Exception
    {
        return postJson(mockMvc, "/auth/accept-invitation", "{\"token\":\"" + token + "\",\"password\":\"" + password
                + "\",\"passwordRepeat\":\"" + passwordRepeat + "\"}");
    }

    private ResultActions login(String password) throws Exception
    {
        return postJson(mockMvc, "/auth/login", "{\"email\":\"" + EMAIL + "\",\"password\":\"" + password + "\"}");
    }

    private void expectStatusInList(String status) throws Exception
    {
        admin.perform(get("/admin/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.email=='" + EMAIL + "')].status", contains(status)));
    }

    private static ResultActions postJson(MockMvc client, String path, String body) throws Exception
    {
        return client.perform(post(path).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private MockMvc mockMvcWithRole(Role role)
    {
        User user = JwtTestSupport.createUser(userRepository, Set.of(role));
        return JwtTestSupport.mockMvcAsUser(context, jwtUtil, user.getId());
    }

    // Wartet, bis insgesamt so viele Mails verschickt wurden, und liefert sie
    private List<SimpleMailMessage> sentMails(int count)
    {
        ArgumentCaptor<SimpleMailMessage> mails = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender, timeout(MAIL_TIMEOUT_MS).times(count)).send(mails.capture());
        // Beim Warten kann Mockito dieselbe Mail mehrfach aufzeichnen, die letzten sind vollstaendig
        List<SimpleMailMessage> all = mails.getAllValues();
        return all.subList(all.size() - count, all.size());
    }

    private void assertNoFurtherMail(int expectedTotal)
    {
        verify(mailSender, after(NO_MAIL_WAIT_MS).times(expectedTotal)).send(any(SimpleMailMessage.class));
    }

    private String tokenFrom(SimpleMailMessage mail)
    {
        Matcher matcher = LINK.matcher(mail.getText());
        assertThat(matcher.find()).isTrue();
        return matcher.group(1);
    }

    private User user()
    {
        return userRepository.findByEmailAddress(EMAIL).orElseThrow();
    }

    private void archive()
    {
        User user = user();
        user.setArchivedAt(LocalDateTime.now());
        userRepository.save(user);
    }

    private InvitationToken savedToken()
    {
        return tokenRepository.findByUserId(user().getId()).orElseThrow();
    }

    private void setExpiry(LocalDateTime expiresAt)
    {
        InvitationToken token = savedToken();
        token.renew(token.getTokenHash(), expiresAt);
        tokenRepository.save(token);
    }
}
