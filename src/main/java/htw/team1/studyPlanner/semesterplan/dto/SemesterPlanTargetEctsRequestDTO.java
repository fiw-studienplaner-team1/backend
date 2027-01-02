package htw.team1.studyPlanner.semesterplan.dto;

// Eigenes ECTS-Ziel eines Semesterplans. null (oder weggelassen) setzt es zurueck,
// dann gilt wieder das allgemeine Ziel des Kontos.
public record SemesterPlanTargetEctsRequestDTO(Integer targetEcts) { }
