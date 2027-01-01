package htw.team1.studyPlanner.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

// Schaltet @Async frei, damit z. B. der Mailversand die Antwort an das Frontend nicht aufhaelt
// TODO: Sobald eine Funktion mit Massenversand entsteht (z. B. Newsletter an einen ganzen Jahrgang),
//  dafuer einen eigenen ThreadPoolTaskExecutor mit kleinem Pool und begrenzter Warteschlange ergaenzen.
//  Bisher nutzt @Async den Standard-Pool von Spring Boot (8 Threads, unbegrenzte Warteschlange). Fuer einzelne
//  Bestaetigungs-Mails reicht das, ein Massenversand wuerde sie aber aufhalten und koennte das
//  Verbindungslimit des Mailservers ueberschreiten.
@Configuration
@EnableAsync
public class AsyncConfig
{
}
