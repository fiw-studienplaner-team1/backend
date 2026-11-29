package htw.team1.studyPlanner.moduleoffering.service;

import htw.team1.studyPlanner.exception.ConflictException;
import htw.team1.studyPlanner.module.entity.StudyModule;
import htw.team1.studyPlanner.moduleoffering.entity.ModuleOffering;
import htw.team1.studyPlanner.moduleoffering.repository.ModuleOfferingRepository;
import htw.team1.studyPlanner.semester.entity.Semester;
import org.springframework.stereotype.Service;

// Logik rund um Modulangebote, genutzt von enrollment/ (Einplanen, Verschieben).
// TODO: ensureOfferings(semester) folgt (legt fehlende Angebote fuer ein Semester an), dann auch mit Logger.
@Service
public class ModuleOfferingService
{

    private final ModuleOfferingRepository moduleOfferingRepository;

    public ModuleOfferingService(ModuleOfferingRepository moduleOfferingRepository)
    {
        this.moduleOfferingRepository = moduleOfferingRepository;
    }

    // Sucht das Angebot des Moduls im angegebenen Semester, sonst 409 Conflict.
    // Bekommt die ganzen Objekte (nicht nur IDs), damit die Meldung Modulname und Semester enthalten kann,
    // z. B. "Modul 'Programmierung 2' wird im SoSe 2027 nicht angeboten." (wird im Frontend als Snackbar angezeigt)
    public ModuleOffering findOfferingOrThrow(StudyModule module, Semester semester)
    {
        return moduleOfferingRepository.findByModuleIdAndSemesterId(module.getId(), semester.getId())
                .orElseThrow(() -> new ConflictException(
                        "Modul '" + module.getName() + "' wird im " + semester.getLabel() + " nicht angeboten."));
    }
}
