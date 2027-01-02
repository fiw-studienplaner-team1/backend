package htw.team1.studyPlanner.prerequisite.dto;

import java.util.List;

// Was das Frontend an POST /prerequisites/check schickt: geplante Aenderungen, die nur durchgespielt werden.
// Leere Liste: aktuellen Stand pruefen.
public record PrerequisiteCheckRequestDTO(List<PlannedChangeDTO> changes)
{
}
