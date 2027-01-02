package htw.team1.studyPlanner.semesterplan.dto;

// Was das Frontend beim Anlegen eines Semesterplans schickt. Body und semesterId sind optional:
// ohne semesterId legt das Backend das Semester nach dem letzten Plan an (bzw. das aktuelle),
// mit semesterId genau dieses Semester (z. B. um eine Luecke wieder zu fuellen).
public record SemesterPlanRequestDTO(Long semesterId) { }
