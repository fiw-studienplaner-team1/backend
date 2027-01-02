package htw.team1.studyPlanner.prerequisite.service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import htw.team1.studyPlanner.enums.EnrollmentStatus;
import htw.team1.studyPlanner.enums.PrerequisiteMode;
import htw.team1.studyPlanner.module.entity.StudyModule;
import htw.team1.studyPlanner.prerequisite.dto.EctsPrerequisiteResponseDTO;
import htw.team1.studyPlanner.prerequisite.dto.PrerequisiteResponseDTO;
import htw.team1.studyPlanner.prerequisite.entity.EctsPrerequisite;
import htw.team1.studyPlanner.prerequisite.entity.Prerequisite;
import htw.team1.studyPlanner.semester.entity.Semester;

// Regeln der Voraussetzungspruefung fuer einen Planungsstand (alle Module einer Studentin).
// Greift nicht auf die Datenbank zu, alle Daten kommen von aussen.
class PrerequisiteChecker
{
	private final List<PlannedModule> plannedModules;

	PrerequisiteChecker(List<PlannedModule> plannedModules)
	{
		this.plannedModules = plannedModules;
	}

	// Prueft eine Modul-Voraussetzung fuer ein Modul, das im Zielsemester liegt (oder liegen soll)
	PrerequisiteResponseDTO checkModulePrerequisite(Prerequisite prerequisite, Semester targetSemester)
	{
		StudyModule predecessor = prerequisite.getPredecessorModule();
		return new PrerequisiteResponseDTO(
				predecessor.getId(),
				predecessor.getModuleNumber(),
				prerequisite.getPrerequisiteMode(),
				predecessor.getName(),
				moduleStatusOf(predecessor.getId()),
				isModulePrerequisiteFulfilled(prerequisite, targetSemester));
	}

	// Prueft eine ECTS-Voraussetzung fuer ein Modul, das im Zielsemester liegt (oder liegen soll)
	EctsPrerequisiteResponseDTO checkEctsPrerequisite(EctsPrerequisite ectsPrerequisite, Long checkedModuleId, Semester targetSemester)
	{
		int achieved = achievedEcts(checkedModuleId, ectsPrerequisite.getPrerequisiteMode(), targetSemester);
		return new EctsPrerequisiteResponseDTO(
				ectsPrerequisite.getMinimumEcts(),
				ectsPrerequisite.getPrerequisiteMode(),
				achieved,
				achieved >= ectsPrerequisite.getMinimumEcts());
	}

	// Status eines Moduls bei der Studentin, ueber alle seine Belegungen zusammengefasst
	private EnrollmentStatus moduleStatusOf(Long moduleId)
	{
		List<EnrollmentStatus> statuses = plannedModules.stream()
				.filter(p -> p.isModule(moduleId))
				.map(PlannedModule::status)
				.toList();

		if (statuses.contains(EnrollmentStatus.BESTANDEN)) return EnrollmentStatus.BESTANDEN;
		if (statuses.contains(EnrollmentStatus.BELEGT)) return EnrollmentStatus.BELEGT;
		if (statuses.contains(EnrollmentStatus.NICHT_BESTANDEN)) return EnrollmentStatus.NICHT_BESTANDEN;
		return EnrollmentStatus.OFFEN;
	}

	// Modul-Voraussetzung erfuellt, wenn eine Belegung des Vorgaengers bestanden ist (egal in welchem Semester)
	// oder vor dem Zielsemester belegt ist (bzw. im selben, wenn der Modus das erlaubt)
	private boolean isModulePrerequisiteFulfilled(Prerequisite prerequisite, Semester targetSemester)
	{
		return plannedModules.stream()
				.filter(p -> p.isModule(prerequisite.getPredecessorModule().getId()))
				.anyMatch(p -> p.status() == EnrollmentStatus.BESTANDEN
						|| (p.status() == EnrollmentStatus.BELEGT
							&& isEarlyEnough(p, targetSemester, prerequisite.getPrerequisiteMode())));
	}

	// Summe der ECTS aus bestandenen und belegten Modulen vor dem Zielsemester
	// (bzw. inkl. Zielsemester, wenn der Modus das erlaubt). Das gepruefte Modul selbst zaehlt nicht mit,
	// und jedes Modul zaehlt nur einmal, auch wenn es mehrere Belegungen hat.
	private int achievedEcts(Long checkedModuleId, PrerequisiteMode mode, Semester targetSemester)
	{
		return plannedModules.stream()
				.filter(p -> p.status() == EnrollmentStatus.BESTANDEN || p.status() == EnrollmentStatus.BELEGT)
				.filter(p -> isEarlyEnough(p, targetSemester, mode))
				.filter(p -> !p.isModule(checkedModuleId))
				.map(PlannedModule::module)
				.collect(Collectors.toMap(StudyModule::getId, StudyModule::getEcts, (a, b) -> a))
				.values().stream()
				.mapToInt(Integer::intValue)
				.sum();
	}

	// Liegt das Modul vor dem Zielsemester (bzw. im selben, wenn der Modus das erlaubt)?
	private static boolean isEarlyEnough(PlannedModule plannedModule, Semester targetSemester, PrerequisiteMode mode)
	{
		LocalDate start = plannedModule.semester().getStartDate();
		LocalDate targetStart = targetSemester.getStartDate();
		return start.isBefore(targetStart) || (mode.isSameSemesterAllowed() && start.isEqual(targetStart));
	}
}
