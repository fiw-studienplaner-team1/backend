package htw.team1.studyPlanner.semesterplan.dto;

// Was das Frontend beim Anlegen eines Semesterplans schickt
// TODO: Die Entity hat targetEcts und targetWeeklyHours, das Request-DTO uebertraegt sie noch nicht
public record SemesterPlanRequestDTO(Long semesterId) { }
