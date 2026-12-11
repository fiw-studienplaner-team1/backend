package htw.team1.studyPlanner.prerequisite.dto;

import htw.team1.studyPlanner.enums.PrerequisiteMode;

// Eine einzelne ECTS-Voraussetzung, z. B. "Bachelorarbeit braucht 141 ECTS".
// Kein Modulbezug (id o.ae.) noetig: Zu welchem Modul sie gehoert, steht im umschliessenden DTO.
public record EctsPrerequisiteResponseDTO(
        int minimumEcts,
        PrerequisiteMode prerequisiteMode,
        int achievedEcts,
        boolean fulfilled)
{
}
