package htw.team1.studyPlanner.prerequisite.service;

import java.time.LocalDate;

import htw.team1.studyPlanner.enrollment.entity.Enrollment;
import htw.team1.studyPlanner.enums.EnrollmentStatus;
import htw.team1.studyPlanner.module.entity.StudyModule;
import htw.team1.studyPlanner.semester.entity.Semester;
import htw.team1.studyPlanner.semesterplan.entity.SemesterPlan;

// Ein Modul in einem Semesterplan mit seinem Status, so wie es die Voraussetzungspruefung braucht.
// Bewusst keine Entity: So lassen sich auch nur gedachte Plaene pruefen, ohne echte Belegungen zu veraendern.
// enrollmentId ist null, wenn das Modul noch nicht eingeplant ist.
record PlannedModule(Long enrollmentId, StudyModule module, SemesterPlan plan, EnrollmentStatus status)
{
	static PlannedModule of(Enrollment enrollment, EnrollmentStatus status)
	{
		return new PlannedModule(
				enrollment.getId(),
				enrollment.getModuleOffering().getModule(),
				enrollment.getSemesterPlan(),
				status);
	}

	// Dasselbe Modul in einem anderen Plan
	PlannedModule movedTo(SemesterPlan targetPlan)
	{
		return new PlannedModule(enrollmentId, module, targetPlan, status);
	}

	boolean isModule(Long moduleId)
	{
		return module.getId().equals(moduleId);
	}

	Semester semester()
	{
		return plan.getSemester();
	}

	LocalDate startDate()
	{
		return semester().getStartDate();
	}
}
