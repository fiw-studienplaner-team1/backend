package htw.team1.studyPlanner.prerequisite.dto;

import htw.team1.studyPlanner.enums.PrerequisiteMode;
import htw.team1.studyPlanner.enums.EnrollmentStatus;

// Eine einzelne Modul-Voraussetzung, gesehen von dem Modul aus, das abgefragt wurde.
public record PrerequisiteResponseDTO(
        Long moduleId,                      // ID des Vorgaengers bzw. Nachfolgers (je nach Endpunkt)
        String moduleNumber,                // Die Nummer (zB B31) des Vorgaengers oder Nachfolgers
        PrerequisiteMode prerequisiteMode,  // NOTWENDIG oder EMPFOHLEN oder NOTWENDIG_ABER_IM_SELBEN_SEMESTER_ERLAUBT
        String moduleName,
        EnrollmentStatus enrollmentStatus,
        boolean fulfilled
)
{
}
