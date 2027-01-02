package htw.team1.studyPlanner.prerequisite.service;

import htw.team1.studyPlanner.enrollment.entity.Enrollment;
import htw.team1.studyPlanner.enums.EnrollmentStatus;
import htw.team1.studyPlanner.module.entity.StudyModule;
import htw.team1.studyPlanner.semester.entity.Semester;

// Ein Modul in einem Semester mit seinem Status, so wie es die Voraussetzungspruefung braucht.
// Bewusst keine Entity: So lassen sich auch nur gedachte Plaene pruefen, ohne echte Belegungen zu veraendern.
record PlannedModule(StudyModule module, Semester semester, EnrollmentStatus status)
{
	static PlannedModule of(Enrollment enrollment, EnrollmentStatus status)
	{
		return new PlannedModule(
				enrollment.getModuleOffering().getModule(),
				enrollment.getSemesterPlan().getSemester(),
				status);
	}

	boolean isModule(Long moduleId)
	{
		return module.getId().equals(moduleId);
	}
}
