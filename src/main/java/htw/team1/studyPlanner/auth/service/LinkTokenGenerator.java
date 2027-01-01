package htw.team1.studyPlanner.auth.service;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;

// Erzeugt die zufaelligen Tokens fuer Links in E-Mails (Bestaetigung, Einladung) und ihren Hash fuer die Datenbank
@Component
public class LinkTokenGenerator
{
    private static final int TOKEN_BYTES = 32;

    private final SecureRandom random = new SecureRandom();

    public String generate()
    {
        byte[] bytes = new byte[TOKEN_BYTES];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    // SHA-256 ohne Salt reicht hier: Das Token ist zufaellig und lang, anders als ein Passwort
    public String hash(String token)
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
