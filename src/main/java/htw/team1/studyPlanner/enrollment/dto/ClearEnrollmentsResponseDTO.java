package htw.team1.studyPlanner.enrollment.dto;

// Antwort von POST /semesterplans/clear-enrollments.
// trotzdem unter Enrollment hinterlegt, da es auf die Belegungen
// angewendet wird. RemovedCount wird aktuell von keinem Frontend-Feature angezeigt
// bleibt aber als Nachweis/fuer spaetere Erweiterungen in der Antwort.
public record ClearEnrollmentsResponseDTO(int removedCount) { }
