package htw.team1.studyPlanner.prerequisite.service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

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
		Optional<PlannedModule> enrollment = relevantEnrollmentOf(predecessor.getId());
		return new PrerequisiteResponseDTO(
				predecessor.getId(),
				predecessor.getModuleNumber(),
				prerequisite.getPrerequisiteMode(),
				predecessor.getName(),
				enrollment.map(PlannedModule::status).orElse(EnrollmentStatus.OFFEN),
				enrollment.map(p -> p.semester().getSemesterLabel()).orElse(null),
				isModulePrerequisiteFulfilled(prerequisite, targetSemester),
				false);
	}

	// Prueft eine ECTS-Voraussetzung fuer ein Modul, das im Zielsemester liegt (oder liegen soll)
	EctsPrerequisiteResponseDTO checkEctsPrerequisite(EctsPrerequisite ectsPrerequisite, Long checkedModuleId, Semester targetSemester)
	{
		int achieved = achievedEcts(checkedModuleId, ectsPrerequisite.getPrerequisiteMode(), targetSemester);
		return new EctsPrerequisiteResponseDTO(
				ectsPrerequisite.getMinimumEcts(),
				ectsPrerequisite.getPrerequisiteMode(),
				achieved,
				achieved >= ectsPrerequisite.getMinimumEcts(),
				false);
	}

	// Die Belegung, die fuer ein Modul zaehlt, wenn es mehrere gibt (z. B. nach nicht bestandenem Versuch wiederholt):
	// die bestandene, sonst die frueheste belegte, sonst die letzte nicht bestandene. Leer, wenn nicht eingeplant.
	private Optional<PlannedModule> relevantEnrollmentOf(Long moduleId)
	{
		Comparator<PlannedModule> byStart = Comparator.comparing(PlannedModule::startDate);
		return withStatus(moduleId, EnrollmentStatus.BESTANDEN).min(byStart)
				.or(() -> withStatus(moduleId, EnrollmentStatus.BELEGT).min(byStart))
				.or(() -> withStatus(moduleId, EnrollmentStatus.NICHT_BESTANDEN).max(byStart));
	}

	private Stream<PlannedModule> withStatus(Long moduleId, EnrollmentStatus status)
	{
		return plannedModules.stream().filter(p -> p.isModule(moduleId) && p.status() == status);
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
		LocalDate start = plannedModule.startDate();
		LocalDate targetStart = targetSemester.getStartDate();
		return start.isBefore(targetStart) || (mode.isSameSemesterAllowed() && start.isEqual(targetStart));
	}
}
