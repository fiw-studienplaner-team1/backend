package htw.team1.studyPlanner.moduleoffering.service;

import htw.team1.studyPlanner.exception.ConflictException;
import htw.team1.studyPlanner.module.entity.StudyModule;
import htw.team1.studyPlanner.module.repository.ModuleRepository;
import htw.team1.studyPlanner.moduleoffering.entity.ModuleOffering;
import htw.team1.studyPlanner.moduleoffering.repository.ModuleOfferingRepository;
import htw.team1.studyPlanner.semester.entity.Semester;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.stream.Collectors;

// Logik rund um Modulangebote, genutzt von enrollment/ (Einplanen, Verschieben)
// und von der Startvorbereitung (config/StartupPreparation).
@Service
public class ModuleOfferingService
{

    // Logger fuer Meldungen in der Konsole
    private final Logger LOG = LoggerFactory.getLogger(getClass());

    private final ModuleOfferingRepository moduleOfferingRepository;
    private final ModuleRepository moduleRepository;

    public ModuleOfferingService(ModuleOfferingRepository moduleOfferingRepository, ModuleRepository moduleRepository)
    {
        this.moduleOfferingRepository = moduleOfferingRepository;
        this.moduleRepository = moduleRepository;
    }

    // Sucht das Angebot des Moduls im angegebenen Semester, sonst 409 Conflict.
    // Bekommt die ganzen Objekte (nicht nur IDs), damit die Meldung Modulname und Semester enthalten kann,
    // z. B. "Modul 'Programmierung 2' wird im SoSe 2027 nicht angeboten." (wird im Frontend als Snackbar angezeigt)
    public ModuleOffering findModuleOfferingOrThrow(StudyModule module, Semester semester)
    {
        return moduleOfferingRepository.findByModuleIdAndSemesterId(module.getId(), semester.getId())
                .orElseThrow(() -> new ConflictException(
                        "Modul '" + module.getName() + "' wird im " + semester.getSemesterLabel() + " nicht angeboten."));
    }

    // Legt fuer ein Semester alle fehlenden Modulangebote an und gibt zurueck, wie viele neu sind.
    // Loescht nie und aendert keine vorhandenen Angebote (z. B. eingetragene Pruefungsform bleibt erhalten).
    // Angeboten wird ein Modul, wenn sein Turnus zum Semester passt ODER es keinen festen Turnus hat
    // (SONST und null immer zusammen, siehe StudyModule.hasNoFixedCycle).
    // TODO: Sobald Lehrende/Admins Angebote pflegen koennen, klaeren, ob automatisch angelegte Angebote
    //  von ihnen bestaetigt bzw. entfernt werden sollen (dann darf ensureOfferings sie nicht wieder anlegen).
    public int ensureOfferings(Semester semester)
    {
        // Vorhandene Angebote des Semesters einmal laden statt pro Modul einzeln nachzufragen
        Set<Long> offeredModuleIds = moduleOfferingRepository.findBySemesterId(semester.getId()).stream()
                .map(offering -> offering.getModule().getId())
                .collect(Collectors.toSet());

        int created = 0;

        // Hinweis: Laedt bei jedem Aufruf alle Module (einmal pro Semester, bei jedem Start).
        // Fuer die FIW-Module unkritisch. Sobald mehrere Studiengaenge/StuPOs verwaltet werden,
        // nur die Module der im Semester gueltigen StuPO laden – sonst entstehen Angebote fuer
        // fremde Studiengaenge. Alternativ per Query direkt nur Module ohne Angebot laden.
        for (StudyModule module : moduleRepository.findAll())
        {
            if (!isOfferedIn(module, semester) || offeredModuleIds.contains(module.getId()))
            {
                continue;
            }
            ModuleOffering offering = new ModuleOffering();
            offering.setModule(module);
            offering.setSemester(semester);
            try
            {
                moduleOfferingRepository.save(offering);
                created++;
            } catch (DataIntegrityViolationException e)
            {
                // Gleichzeitiges Anlegen: Das Angebot wurde gerade woanders angelegt
                // (Unique-Constraint Modul + Semester). Dann gibt es es schon, nichts zu tun.
            }
        }

        if (created > 0)
        {
            LOG.info("{} Modulangebote fuer {} ergaenzt", created, semester.getSemesterLabel());
        }
        return created;
    }

    // Wird das Modul in diesem Semester angeboten? Turnus passt oder kein fester Turnus (SONST/null)
    private static boolean isOfferedIn(StudyModule module, Semester semester)
    {
        return module.hasNoFixedCycle() || module.getCycle() == semester.getCycle();
    }
}
