package htw.team1.studyPlanner.semesterplan.dto;

// Was das Frontend beim Anlegen eines Semesterplans schickt. Body und semesterId sind optional:
// ohne semesterId legt das Backend das Semester nach dem letzten Plan an (bzw. das aktuelle),
// mit semesterId genau dieses Semester (z. B. um eine Luecke wieder zu fuellen).
// TODO: Die Entity hat targetEcts und targetWeeklyHours, das Request-DTO uebertraegt sie noch nicht
public record SemesterPlanRequestDTO(Long semesterId) { }
