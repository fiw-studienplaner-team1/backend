package htw.team1.studyPlanner.auth.service;

import htw.team1.studyPlanner.auth.entity.InvitationToken;
import htw.team1.studyPlanner.auth.event.InvitationMailRequestedEvent;
import htw.team1.studyPlanner.auth.repository.InvitationTokenRepository;
import htw.team1.studyPlanner.exception.ConflictException;
import htw.team1.studyPlanner.exception.LinkExpiredException;
import htw.team1.studyPlanner.exception.ResourceNotFoundException;
import htw.team1.studyPlanner.user.entity.User;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

// Erzeugt und prueft die Links, mit denen Eingeladene ihr Passwort festlegen
@Service
public class InvitationService
{
    private final InvitationTokenRepository tokenRepository;
    private final LinkTokenGenerator tokenGenerator;
    private final PasswordEncoder passwordEncoder;
    private final ApplicationEventPublisher eventPublisher;
    private final long validDays;

    public InvitationService(InvitationTokenRepository tokenRepository,
                             LinkTokenGenerator tokenGenerator,
                             PasswordEncoder passwordEncoder,
                             ApplicationEventPublisher eventPublisher,
                             @Value("${app.invitation.valid-days}") long validDays)
    {
        this.tokenRepository = tokenRepository;
        this.tokenGenerator = tokenGenerator;
        this.passwordEncoder = passwordEncoder;
        this.eventPublisher = eventPublisher;
        this.validDays = validDays;
    }

    // Passwort-Hash fuer Konten, deren Einladung noch offen ist. Der Wert dahinter ist zufaellig und wird
    // nirgends gespeichert, damit kann sich also niemand anmelden.
    public String unusablePasswordHash()
    {
        return passwordEncoder.encode(tokenGenerator.generate());
    }

    // Erzeugt den ersten Link und stoesst den Mailversand an
    @Transactional
    public void invite(User user)
    {
        renewAndSend(new InvitationToken(user));
    }

    // Erzeugt einen neuen Link, der alte wird ungueltig
    @Transactional
    public void resend(Long userId)
    {
        InvitationToken invitation = tokenRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Für dieses Konto gibt es keine Einladung."));
        if (invitation.getUser().getArchivedAt() != null)
            throw new ConflictException("Das Konto ist archiviert.");
        if (invitation.getUsedAt() != null)
            throw new ConflictException("Die Einladung wurde schon angenommen.");
        renewAndSend(invitation);
    }

    // Setzt das Passwort und aktiviert das Konto. Die E-Mail-Adresse gilt damit als bestaetigt,
    // denn der Link stand nur in der Mail.
    @Transactional
    public void accept(String token, String password, String passwordRepeat)
    {
        CredentialRules.validatePassword(password, passwordRepeat);
        InvitationToken invitation = tokenRepository.findByTokenHash(tokenGenerator.hash(token))
                .filter(t -> t.getUser().getArchivedAt() == null)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Der Einladungslink ist ungültig oder wurde durch einen neueren ersetzt."));
        if (invitation.getUsedAt() != null)
            throw new ConflictException("Der Einladungslink wurde schon benutzt.");
        LocalDateTime now = LocalDateTime.now();
        if (!now.isBefore(invitation.getExpiresAt()))
            throw new LinkExpiredException(
                    "Der Einladungslink ist abgelaufen. Bitte lassen Sie sich von den Admins einen neuen schicken.");

        invitation.setUsedAt(now);
        User user = invitation.getUser();
        user.setPassword(passwordEncoder.encode(password));
        user.setEmailVerifiedAt(now);
    }

    // true, solange die Einladung nicht angenommen ist, auch wenn der Link schon abgelaufen ist
    public boolean hasOpenInvitation(User user)
    {
        return tokenRepository.existsByUserIdAndUsedAtIsNull(user.getId());
    }

    private void renewAndSend(InvitationToken invitation)
    {
        String token = tokenGenerator.generate();
        invitation.renew(tokenGenerator.hash(token), LocalDateTime.now().plusDays(validDays));
        tokenRepository.save(invitation);

        User user = invitation.getUser();
        eventPublisher.publishEvent(
                new InvitationMailRequestedEvent(user.getEmailAddress(), user.getUsername(), token));
    }
}
