package htw.team1.studyPlanner.auth.controller;

import htw.team1.studyPlanner.auth.entity.EmailVerificationToken;
import htw.team1.studyPlanner.auth.repository.EmailVerificationTokenRepository;
import htw.team1.studyPlanner.semester.repository.SemesterRepository;
import htw.team1.studyPlanner.student.repository.StudentRepository;
import htw.team1.studyPlanner.user.entity.User;
import htw.team1.studyPlanner.user.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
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

import java.time.LocalDateTime;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.emptyString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.after;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Bewusst ohne @Transactional: Die Mail geht erst nach dem Commit raus, und den gaebe es sonst nicht.
// Deshalb raeumt cleanUp() die Daten selbst auf.
@SpringBootTest
@AutoConfigureMockMvc
class EmailVerificationTest
{
    private static final String EMAIL = "bestaetigung@example.com";
    private static final Pattern LINK = Pattern.compile("http://localhost:4200/verify-email\\?token=([\\w-]+)");
    // Der Versand laeuft im Hintergrund, die Tests warten hoechstens so lange darauf
    private static final int MAIL_TIMEOUT_MS = 5000;
    // So lange warten Tests, die pruefen, dass KEINE weitere Mail kommt
    private static final int NO_MAIL_WAIT_MS = 300;

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private StudentRepository studentRepository;
    @Autowired
    private SemesterRepository semesterRepository;
    @Autowired
    private EmailVerificationTokenRepository tokenRepository;
    @MockitoBean
    private JavaMailSender mailSender;

    @AfterEach
    void cleanUp()
    {
        tokenRepository.deleteAll();
        studentRepository.deleteAll();
        userRepository.deleteAll();
        semesterRepository.deleteAll();
    }

    @Test
    void register_ShouldSendMailWithVerificationLink() throws Exception
    {
        register();

        SimpleMailMessage mail = sentMails(1).getFirst();
        assertThat(mail.getTo()).containsExactly(EMAIL);
        assertThat(mail.getFrom()).isEqualTo("noreply@example.com");
        assertThat(mail.getText()).containsPattern(LINK);
        // In der Datenbank darf nur der Hash stehen
        assertThat(savedToken().getTokenHash()).isNotEqualTo(tokenFrom(mail));
    }

    @Test
    void register_WhenMailServerFails_ShouldKeepAccount() throws Exception
    {
        doThrow(new MailSendException("Mailserver nicht erreichbar")).when(mailSender).send(any(SimpleMailMessage.class));

        register();

        assertThat(userRepository.findByEmailAddress(EMAIL)).isPresent();
    }

    @Test
    void verify_WhenLinkIsValid_ShouldVerifyEmailAndAllowLogin() throws Exception
    {
        register();
        login("student123").andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message", containsString("bestätige")));

        verifyEmail(tokenFrom(sentMails(1).getFirst())).andExpect(status().isNoContent());

        assertThat(user().getEmailVerifiedAt()).isNotNull();
        login("student123").andExpect(status().isOk()).andExpect(jsonPath("$.token", not(emptyString())));
    }

    @Test
    void verify_WhenLinkIsAlreadyUsed_ShouldReturnConflict() throws Exception
    {
        register();
        String token = tokenFrom(sentMails(1).getFirst());
        verifyEmail(token).andExpect(status().isNoContent());

        verifyEmail(token).andExpect(status().isConflict());
    }

    @Test
    void verify_WhenLinkIsExpired_ShouldReturnGone() throws Exception
    {
        register();
        String token = tokenFrom(sentMails(1).getFirst());
        moveTokenToPast(25);

        verifyEmail(token).andExpect(status().isGone());

        assertThat(user().getEmailVerifiedAt()).isNull();
    }

    @Test
    void verify_WhenLinkIsJustBeforeExpiry_ShouldStillSucceed() throws Exception
    {
        register();
        String token = tokenFrom(sentMails(1).getFirst());
        setTokenTimes(savedToken().getCreatedAt(), LocalDateTime.now().plusSeconds(5));

        verifyEmail(token).andExpect(status().isNoContent());
    }

    @Test
    void verify_WhenLinkJustExpired_ShouldReturnGone() throws Exception
    {
        register();
        String token = tokenFrom(sentMails(1).getFirst());
        setTokenTimes(savedToken().getCreatedAt(), LocalDateTime.now().minusSeconds(1));

        verifyEmail(token).andExpect(status().isGone());
    }

    @Test
    void verify_WhenLinkIsWrong_ShouldReturnNotFound() throws Exception
    {
        register();

        verifyEmail("falsches-token").andExpect(status().isNotFound());

        assertThat(user().getEmailVerifiedAt()).isNull();
    }

    @Test
    void verify_WhenTokenIsMissing_ShouldReturnBadRequest() throws Exception
    {
        verifyEmail("").andExpect(status().isBadRequest());
    }

    @Test
    void login_WhenUnverifiedAndPasswordIsWrong_ShouldReturnUnauthorized() throws Exception
    {
        register();

        // Kein 403, sonst wuerden Fremde erfahren, dass es das Konto gibt
        login("falsch123").andExpect(status().isUnauthorized());
    }

    @Test
    void resend_ShouldSendNewLinkAndInvalidateOldOne() throws Exception
    {
        register();
        String oldToken = tokenFrom(sentMails(1).getFirst());
        moveTokenToPast(1);

        // Andere Schreibweise der Adresse gehoert zum selben Konto
        resend(EMAIL.toUpperCase()).andExpect(status().isNoContent());

        String newToken = tokenFrom(sentMails(2).getLast());
        assertThat(newToken).isNotEqualTo(oldToken);
        verifyEmail(oldToken).andExpect(status().isNotFound());
        verifyEmail(newToken).andExpect(status().isNoContent());
    }

    @Test
    void resend_WhenLastMailWasJustSent_ShouldNotSendAgain() throws Exception
    {
        register();
        String token = tokenFrom(sentMails(1).getFirst());

        resend(EMAIL).andExpect(status().isNoContent());

        assertNoFurtherMail(1);
        verifyEmail(token).andExpect(status().isNoContent());
    }

    @Test
    void resend_WhenCooldownNotYetPassed_ShouldNotSendMail() throws Exception
    {
        register();
        // 55 statt 59 Sekunden: etwas Luft, damit der Test auch auf einem langsamen Rechner stabil bleibt
        setTokenTimes(LocalDateTime.now().minusSeconds(55), savedToken().getExpiresAt());

        resend(EMAIL).andExpect(status().isNoContent());

        assertNoFurtherMail(1);
    }

    @Test
    void resend_WhenCooldownJustPassed_ShouldSendNewMail() throws Exception
    {
        register();
        setTokenTimes(LocalDateTime.now().minusSeconds(61), savedToken().getExpiresAt());

        resend(EMAIL).andExpect(status().isNoContent());

        sentMails(2);
    }

    @Test
    void resend_WhenAccountIsArchived_ShouldNotSendMail() throws Exception
    {
        register();
        // Sperrzeit ablaufen lassen, sonst kaeme schon deshalb keine Mail
        moveTokenToPast(1);
        User archived = user();
        archived.setArchivedAt(LocalDateTime.now());
        userRepository.save(archived);

        resend(EMAIL).andExpect(status().isNoContent());

        assertNoFurtherMail(1);
    }

    @Test
    void resend_WhenAlreadyVerified_ShouldNotSendMail() throws Exception
    {
        register();
        verifyEmail(tokenFrom(sentMails(1).getFirst())).andExpect(status().isNoContent());
        moveTokenToPast(1);

        resend(EMAIL).andExpect(status().isNoContent());

        assertNoFurtherMail(1);
    }

    @Test
    void resend_WhenEmailIsUnknown_ShouldAnswerTheSameWithoutMail() throws Exception
    {
        resend("unbekannt@example.com").andExpect(status().isNoContent());

        assertNoFurtherMail(0);
    }

    private void register() throws Exception
    {
        postJson("/auth/register", "{\"username\":\"Test Studentin\",\"matriculationCycle\":\"WISE\","
                + "\"matriculationYear\":2020,\"studyMode\":\"VOLLZEIT\",\"email\":\"" + EMAIL + "\","
                + "\"password\":\"student123\",\"passwordRepeat\":\"student123\"}")
                .andExpect(status().isCreated());
        // Immer auf die Mail warten, sonst zaehlt sie womoeglich erst im naechsten Test mit
        sentMails(1);
    }

    private ResultActions login(String password) throws Exception
    {
        return postJson("/auth/login", "{\"email\":\"" + EMAIL + "\",\"password\":\"" + password + "\"}");
    }

    private ResultActions verifyEmail(String token) throws Exception
    {
        return postJson("/auth/verify-email", "{\"token\":\"" + token + "\"}");
    }

    private ResultActions resend(String email) throws Exception
    {
        return postJson("/auth/resend-verification", "{\"email\":\"" + email + "\"}");
    }

    private ResultActions postJson(String path, String body) throws Exception
    {
        return mockMvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content(body));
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

    private EmailVerificationToken savedToken()
    {
        return tokenRepository.findByUserId(user().getId()).orElseThrow();
    }

    // Tut so, als waere der Link schon vor so vielen Stunden verschickt worden
    private void moveTokenToPast(int hours)
    {
        EmailVerificationToken token = savedToken();
        setTokenTimes(token.getCreatedAt().minusHours(hours), token.getExpiresAt().minusHours(hours));
    }

    // Setzt Versand- und Ablaufzeitpunkt direkt, fuer die Tests an den Zeitgrenzen
    private void setTokenTimes(LocalDateTime createdAt, LocalDateTime expiresAt)
    {
        EmailVerificationToken token = savedToken();
        LocalDateTime usedAt = token.getUsedAt();
        token.renew(token.getTokenHash(), createdAt, expiresAt);
        token.setUsedAt(usedAt);
        tokenRepository.save(token);
    }
}
