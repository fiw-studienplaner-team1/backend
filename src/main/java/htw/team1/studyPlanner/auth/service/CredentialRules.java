package htw.team1.studyPlanner.auth.service;

import htw.team1.studyPlanner.exception.InvalidRequestException;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

// Gemeinsame Regeln fuer E-Mail und Passwort, egal ob sich jemand registriert oder eingeladen wurde
public final class CredentialRules
{
    // BCrypt verarbeitet hoechstens 72 Bytes (Umlaute/Emojis zaehlen mehrfach)
    private static final int MAX_PASSWORD_BYTES = 72;

    private CredentialRules()
    {
    }

    // Vereinheitlicht die E-Mail (ohne Leerzeichen am Rand, nur Kleinbuchstaben), damit Anna@x.de und anna@x.de dasselbe Konto sind
    public static String normalizeEmail(String email)
    {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    // Die Mindest- und Hoechstlaenge in Zeichen pruefen schon die DTOs
    public static void validatePassword(String password, String passwordRepeat)
    {
        if (!password.equals(passwordRepeat))
            throw new InvalidRequestException("Passwörter stimmen nicht überein");
        if (password.getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_BYTES)
            throw new InvalidRequestException("Das Passwort ist zu lang.");
    }
}
