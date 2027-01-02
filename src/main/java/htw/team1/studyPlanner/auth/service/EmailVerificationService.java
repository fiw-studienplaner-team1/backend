package htw.team1.studyPlanner.auth.service;

import htw.team1.studyPlanner.auth.entity.EmailVerificationToken;
import htw.team1.studyPlanner.auth.event.VerificationMailRequestedEvent;
import htw.team1.studyPlanner.auth.repository.EmailVerificationTokenRepository;
import htw.team1.studyPlanner.exception.ConflictException;
import htw.team1.studyPlanner.exception.LinkExpiredException;
import htw.team1.studyPlanner.exception.ResourceNotFoundException;
import htw.team1.studyPlanner.user.entity.User;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

// Erzeugt und prueft die Links, mit denen Studentinnen ihre E-Mail-Adresse bestaetigen
@Service
public class EmailVerificationService
{
    private final EmailVerificationTokenRepository tokenRepository;
    private final LinkTokenGenerator tokenGenerator;
    private final ApplicationEventPublisher eventPublisher;
    private final long validHours;
    private final long resendCooldownSeconds;

    public EmailVerificationService(EmailVerificationTokenRepository tokenRepository,
                                    LinkTokenGenerator tokenGenerator,
                                    ApplicationEventPublisher eventPublisher,
                                    @Value("${app.email-verification.valid-hours}") long validHours,
                                    @Value("${app.email-verification.resend-cooldown-seconds}") long resendCooldownSeconds)
    {
        this.tokenRepository = tokenRepository;
        this.tokenGenerator = tokenGenerator;
        this.eventPublisher = eventPublisher;
        this.validHours = validHours;
        this.resendCooldownSeconds = resendCooldownSeconds;
    }

    // Erzeugt einen neuen Link (ein alter wird ungueltig) und stoesst den Mailversand an
    @Transactional
    public void createAndSend(User user)
    {
        String token = tokenGenerator.generate();
        LocalDateTime now = LocalDateTime.now();
        EmailVerificationToken entity = tokenRepository.findByUserId(user.getId())
                .orElseGet(() -> new EmailVerificationToken(user));
        entity.renew(tokenGenerator.hash(token), now, now.plusHours(validHours));
        tokenRepository.save(entity);

        eventPublisher.publishEvent(
                new VerificationMailRequestedEvent(user.getEmailAddress(), user.getUsername(), token));
    }

    // Wie createAndSend, aber nicht fuer bestaetigte Konten und nicht mehrmals kurz hintereinander
    // (sonst liesse sich ein fremdes Postfach mit Mails fluten)
    @Transactional
    public void resend(User user)
    {
        if (user.getEmailVerifiedAt() != null)
            return;
        LocalDateTime cooldownStart = LocalDateTime.now().minusSeconds(resendCooldownSeconds);
        boolean sentRecently = tokenRepository.findByUserId(user.getId())
                .filter(token -> token.getCreatedAt().isAfter(cooldownStart))
                .isPresent();
        if (!sentRecently)
            createAndSend(user);
    }

    @Transactional
    public void verify(String token)
    {
        EmailVerificationToken entity = tokenRepository.findByTokenHash(tokenGenerator.hash(token))
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Der Bestätigungslink ist ungültig oder wurde durch einen neueren ersetzt."));
        if (entity.getUsedAt() != null)
            throw new ConflictException("Der Bestätigungslink wurde schon benutzt.");
        LocalDateTime now = LocalDateTime.now();
        if (!now.isBefore(entity.getExpiresAt()))
            throw new LinkExpiredException("Der Bestätigungslink ist abgelaufen. Bitte fordere einen neuen an.");

        entity.setUsedAt(now);
        entity.getUser().setEmailVerifiedAt(now);
    }
}
