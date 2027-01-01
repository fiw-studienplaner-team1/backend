package htw.team1.studyPlanner.auth.event;

import htw.team1.studyPlanner.mail.service.MailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

// Verschickt die Bestaetigungs-Mail erst nach dem Commit (sonst ginge sie auch bei einer
// fehlgeschlagenen Registrierung raus) und im Hintergrund.
@Component
public class VerificationMailListener
{

    // Logger fuer Meldungen in der Konsole
    private final Logger LOG = LoggerFactory.getLogger(getClass());

    private final MailService mailService;
    private final String frontendBaseUrl;
    private final long validHours;

    public VerificationMailListener(MailService mailService,
                                    @Value("${app.frontend.base-url}") String frontendBaseUrl,
                                    @Value("${app.email-verification.valid-hours}") long validHours)
    {
        this.mailService = mailService;
        this.frontendBaseUrl = frontendBaseUrl;
        this.validHours = validHours;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void sendVerificationMail(VerificationMailRequestedEvent event)
    {
        String text = """
                Hallo %s,

                bitte bestätige deine E-Mail-Adresse für die Nutzung von planIT FIW über diesen Link:

                %s/verify-email?token=%s

                Der Link ist %d Stunden gültig und kann nur einmal benutzt werden.
                Falls du dich nicht bei planIT FIW registriert hast, kannst du diese E-Mail ignorieren.

                Viele Grüße
                dein Team von planIT FIW
                """.formatted(event.username(), frontendBaseUrl, event.token(), validHours);
        try
        {
            mailService.send(event.email(), "planIT FIW: Bitte bestätige deine E-Mail-Adresse", text);
        } catch (MailException e)
        {
            // Das Konto bleibt bestehen, der Link laesst sich erneut anfordern
            LOG.error("Bestaetigungs-Mail konnte nicht verschickt werden", e);
        }
    }
}
