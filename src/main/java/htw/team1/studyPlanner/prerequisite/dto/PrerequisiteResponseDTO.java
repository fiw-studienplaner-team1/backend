package htw.team1.studyPlanner.prerequisite.dto;

import htw.team1.studyPlanner.enums.PrerequisiteMode;
import htw.team1.studyPlanner.enums.EnrollmentStatus;

// Eine einzelne Modul-Voraussetzung (Vorgaenger) eines geprueften Moduls
public record PrerequisiteResponseDTO(
        Long moduleId,                      // ID des Vorgaengers
        String moduleNumber,                // Die Nummer (zB B31) des Vorgaengers
        PrerequisiteMode prerequisiteMode,  // siehe PrerequisiteMode
        String moduleName,
        EnrollmentStatus enrollmentStatus,
        String semesterLabel,               // Semester, in dem das Modul liegt (zB "SoSe 2027"), null wenn nicht eingeplant
        boolean fulfilled,
        boolean newlyBroken                 // notwendig und faellt erst durch die geplanten Aenderungen weg
)
{
    public PrerequisiteResponseDTO withNewlyBroken(boolean newlyBroken)
    {
        return new PrerequisiteResponseDTO(moduleId, moduleNumber, prerequisiteMode, moduleName, enrollmentStatus,
                semesterLabel, fulfilled, newlyBroken);
    }
}
