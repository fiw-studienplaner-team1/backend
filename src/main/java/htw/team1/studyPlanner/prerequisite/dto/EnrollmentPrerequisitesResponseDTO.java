package htw.team1.studyPlanner.prerequisite.dto;

import java.util.List;

// Voraussetzungen einer Belegung nach den geplanten Aenderungen (POST /prerequisites/check)
public record EnrollmentPrerequisitesResponseDTO(
        Long enrollmentId,                                      // null, wenn das Modul erst eingeplant werden soll
        Long semesterPlanId,                                    // Plan, in dem das Modul nach den Aenderungen liegt
        Long moduleId,
        String moduleNumber,
        String moduleName,
        List<EctsPrerequisiteResponseDTO> ectsPrerequisites,
        List<PrerequisiteResponseDTO> modulePrerequisites)
{
}
