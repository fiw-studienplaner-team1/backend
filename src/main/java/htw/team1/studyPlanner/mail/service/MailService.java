package htw.team1.studyPlanner.mail.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

// Verschickt einfache Text-Mails. Kennt bewusst nur Versand und Absender, nicht den Anlass,
// damit ihn alle Funktionen nutzen koennen (z. B. E-Mail-Bestaetigung, spaeter Newsletter).
@Service
public class MailService
{
    private final JavaMailSender mailSender;
    private final String from;

    public MailService(JavaMailSender mailSender, @Value("${app.mail.from}") String from)
    {
        this.mailSender = mailSender;
        this.from = from;
    }

    // Wirft eine MailException, wenn der Mailserver nicht erreichbar ist oder ablehnt
    public void send(String to, String subject, String text)
    {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);
        mailSender.send(message);
    }
}
