package htw.team1.studyPlanner.semesterplan.dto;

import htw.team1.studyPlanner.enums.SemesterPlanType;

// Was das Frontend beim Kennzeichnen eines Semesterplans schickt
public record SemesterPlanTypeRequestDTO(SemesterPlanType semesterPlanType) { }
