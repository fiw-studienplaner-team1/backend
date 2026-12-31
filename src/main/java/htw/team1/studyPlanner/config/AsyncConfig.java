package htw.team1.studyPlanner.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

// Schaltet @Async frei, damit z. B. der Mailversand die Antwort an das Frontend nicht aufhaelt
@Configuration
@EnableAsync
public class AsyncConfig
{
}
