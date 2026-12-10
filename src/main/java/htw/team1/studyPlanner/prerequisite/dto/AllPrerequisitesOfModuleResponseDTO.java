package htw.team1.studyPlanner.prerequisite.dto;

import htw.team1.studyPlanner.enums.PrerequisiteMode;
import htw.team1.studyPlanner.prerequisite.entity.EctsPrerequisite;

import java.util.List;

// Alle Voraussetzungen eines Moduls, also Vorgaenger-Module, aber auch ECTS
public record AllPrerequisitesOfModuleResponseDTO(
        Long id,                                                // ID des abgefragten Moduls
        String moduleNumber,                                    // Modulnummer des abgefragten Moduls
        List<EctsPrerequisiteResponseDTO> ectsPrerequisites,    // Liste aus den ECTS-Vorraussetzungen des Moduls
        List<PrerequisiteResponseDTO> modulePrerequisites)      // Liste aus den Vorgaenger-Modulen
{
}