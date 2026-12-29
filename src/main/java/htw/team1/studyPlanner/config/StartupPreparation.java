package htw.team1.studyPlanner.config;

import htw.team1.studyPlanner.moduleoffering.service.ModuleOfferingService;
import htw.team1.studyPlanner.semester.entity.Semester;
import htw.team1.studyPlanner.semester.service.SemesterService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.List;

// Bereitet beim Start der Anwendung Semester und Modulangebote vor, damit das Frontend
// zukuenftige Semester anzeigen und Module darin einplanen kann.
// Laeuft einmal, sobald die Anwendung bereit ist (also nach data.sql).
// In den Tests abgeschaltet (studyplanner.startup-preparation.enabled=false), weil sie eine leere DB erwarten.
// TODO: Beim Live-Gang zusaetzlich per Cron-Job zum Semesterwechsel ausfuehren
//  (@Scheduled(cron = "0 0 3 1 4,10 *"), braucht @EnableScheduling), damit auch ohne Neustart
//  immer 6 Semester vorbereitet sind.
// Vergangene Semester ab dem Studienbeginn werden hier nicht angelegt: Das macht
// SemesterPlanService.createStartPlans bei Bedarf, zusammen mit den Modulangeboten.
@Component
@ConditionalOnProperty(name = "studyplanner.startup-preparation.enabled", havingValue = "true", matchIfMissing = true)
public class StartupPreparation
{

    // Logger fuer Meldungen in der Konsole
    private final Logger LOG = LoggerFactory.getLogger(getClass());

    // Aktuelles Semester + 5 folgende
    private static final int SEMESTERS_TO_PREPARE = 6;

    private final SemesterService semesterService;
    private final ModuleOfferingService moduleOfferingService;

    public StartupPreparation(SemesterService semesterService, ModuleOfferingService moduleOfferingService)
    {
        this.semesterService = semesterService;
        this.moduleOfferingService = moduleOfferingService;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void prepare()
    {
        try
        {
            // 1. Aktuelles und folgende Semester anlegen, falls sie fehlen
            List<Semester> upcoming = semesterService.getOrCreateUpcomingSemestersFromNow(SEMESTERS_TO_PREPARE);

            // 2. Fuer ALLE Semester (auch vergangene aus data.sql) fehlende Angebote anlegen
            List<Semester> allSemesters = semesterService.findAll();
            int createdModuleOfferings = 0;
            for (Semester semester : allSemesters)
            {
                createdModuleOfferings += moduleOfferingService.ensureOfferings(semester);
            }

            LOG.info("Startvorbereitung: {} Semester geprueft (vorbereitet bis {}), {} Modulangebote ergaenzt",
                    allSemesters.size(), upcoming.get(upcoming.size() - 1).getSemesterLabel(), createdModuleOfferings);
        } catch (RuntimeException e)
        {
            // Die Anwendung soll trotzdem starten. Fehlende Semester/Angebote fallen dann beim
            // Einplanen als 409 "nicht angeboten" auf; Ursache steht hier im Log.
            LOG.error("Startvorbereitung fehlgeschlagen", e);
        }
    }
}
