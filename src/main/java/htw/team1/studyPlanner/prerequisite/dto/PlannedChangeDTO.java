package htw.team1.studyPlanner.prerequisite.dto;

// Eine geplante Aenderung. Gesetzt ist entweder enrollmentId oder moduleId:
// - Einplanen:   moduleId + targetSemesterPlanId
// - Verschieben: enrollmentId + targetSemesterPlanId
// - Loeschen:    nur enrollmentId
public record PlannedChangeDTO(Long enrollmentId, Long moduleId, Long targetSemesterPlanId)
{
}
