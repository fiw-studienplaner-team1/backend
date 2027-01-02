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

// Verschickt die Einladungs-Mail erst nach dem Commit (sonst ginge sie auch raus, wenn das Anlegen
// des Kontos fehlschlaegt) und im Hintergrund.
@Component
public class InvitationMailListener
{

    // Logger fuer Meldungen in der Konsole
    private final Logger LOG = LoggerFactory.getLogger(getClass());

    private final MailService mailService;
    private final String frontendBaseUrl;
    private final long validDays;

    public InvitationMailListener(MailService mailService,
                                  @Value("${app.frontend.base-url}") String frontendBaseUrl,
                                  @Value("${app.invitation.valid-days}") long validDays)
    {
        this.mailService = mailService;
        this.frontendBaseUrl = frontendBaseUrl;
        this.validDays = validDays;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void sendInvitationMail(InvitationMailRequestedEvent event)
    {
        String text = """
                Guten Tag %s,

                für Sie wurde ein Konto für Lehrende bei planIT FIW angelegt. Bitte legen Sie über diesen Link Ihr Passwort fest:

                %s/accept-invitation?token=%s

                Der Link ist %d Tage gültig und kann nur einmal benutzt werden.
                Falls er abgelaufen ist, können Admins von planIT FIW Ihnen einen neuen schicken.

                Viele Grüße
                Ihr Team von planIT FIW
                """.formatted(event.username(), frontendBaseUrl, event.token(), validDays);
        try
        {
            mailService.send(event.email(), "planIT FIW: Einladung für Lehrende", text);
        } catch (MailException e)
        {
            // Das Konto bleibt bestehen, Admins koennen die Einladung erneut senden
            LOG.error("Einladungs-Mail konnte nicht verschickt werden", e);
        }
    }
}
