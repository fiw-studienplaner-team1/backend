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

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

// Erzeugt und prueft die Links, mit denen Studentinnen ihre E-Mail-Adresse bestaetigen
@Service
public class EmailVerificationService
{
    private static final int TOKEN_BYTES = 32;

    private final EmailVerificationTokenRepository tokenRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final long validHours;
    private final long resendCooldownSeconds;
    private final SecureRandom random = new SecureRandom();

    public EmailVerificationService(EmailVerificationTokenRepository tokenRepository,
                                    ApplicationEventPublisher eventPublisher,
                                    @Value("${app.email-verification.valid-hours}") long validHours,
                                    @Value("${app.email-verification.resend-cooldown-seconds}") long resendCooldownSeconds)
    {
        this.tokenRepository = tokenRepository;
        this.eventPublisher = eventPublisher;
        this.validHours = validHours;
        this.resendCooldownSeconds = resendCooldownSeconds;
    }

    // Erzeugt einen neuen Link (ein alter wird ungueltig) und stoesst den Mailversand an
    @Transactional
    public void createAndSend(User user)
    {
        String token = generateToken();
        LocalDateTime now = LocalDateTime.now();
        EmailVerificationToken entity = tokenRepository.findByUserId(user.getId())
                .orElseGet(() -> new EmailVerificationToken(user));
        entity.renew(hash(token), now, now.plusHours(validHours));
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
        EmailVerificationToken entity = tokenRepository.findByTokenHash(hash(token))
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

    private String generateToken()
    {
        byte[] bytes = new byte[TOKEN_BYTES];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    // SHA-256 ohne Salt reicht hier: Das Token ist zufaellig und lang, anders als ein Passwort
    private String hash(String token)
    {
        try
        {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e)
        {
            throw new IllegalStateException("SHA-256 ist nicht verfuegbar", e);
        }
    }
}
