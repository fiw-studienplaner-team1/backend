package htw.team1.studyPlanner.semesterplan.dto;

import htw.team1.studyPlanner.enrollment.dto.EnrollmentResponseDTO;
import htw.team1.studyPlanner.enums.SemesterPlanType;

import java.util.List;

// Ein Semesterplan, wie ihn das Frontend sieht. Wird von POST (neuer Plan, modules = [])
// und GET (alle Plaene mit ihren Belegungen) zurueckgegeben.
// TODO: Im FE-Refinement anpassen: JSON-Feld modules -> enrollments (Eintraege sind Belegungen, id = Belegungs-ID),
//  hier und im Frontend plan.modules (Interface Semesterplan). Nur gemeinsam aendern, sonst bricht die Planansicht.
// targetEcts: eigenes ECTS-Ziel des Plans, null = keins. effectiveTargetEcts: das geltende Ziel
// (das eigene, sonst das allgemeine des Kontos).
public record SemesterPlanResponseDTO(Long id, Long semesterId, String semesterLabel,
                                      List<EnrollmentResponseDTO> modules,
                                      boolean locked,
                                      SemesterPlanType semesterPlanType,
                                      Integer targetEcts,
                                      int effectiveTargetEcts)
{
}

