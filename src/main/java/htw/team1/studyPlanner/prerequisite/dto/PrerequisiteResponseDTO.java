package htw.team1.studyPlanner.prerequisite.dto;

import htw.team1.studyPlanner.enums.PrerequisiteMode;

// Eine einzelne Modul-Voraussetzung, gesehen von dem Modul aus, das abgefragt wurde.
// Wird fuer /predecessors und /successors benutzt: Bei /predecessors steht hier das
// vorausgesetzte Modul, bei /successors das Modul, das darauf aufbaut.
public record PrerequisiteResponseDTO(
        Long moduleId,                      // ID des Vorgaengers bzw. Nachfolgers (je nach Endpunkt)
        String moduleNumber,                // Die Nummer (zB B31) des Vorgaengers oder Nachfolgers
        PrerequisiteMode prerequisiteMode)  // NOTWENDIG oder EMPFOHLEN oder NOTWENDIG_ABER_IM_SELBEN_SEMESTER_ERLAUBT
{
}
