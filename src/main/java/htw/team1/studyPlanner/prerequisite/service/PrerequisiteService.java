package htw.team1.studyPlanner.prerequisite.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import htw.team1.studyPlanner.enrollment.entity.Enrollment;
import htw.team1.studyPlanner.enrollment.repository.EnrollmentRepository;
import htw.team1.studyPlanner.enrollment.service.EnrollmentStatusService;
import htw.team1.studyPlanner.enums.EnrollmentStatus;
import htw.team1.studyPlanner.exception.InvalidRequestException;
import htw.team1.studyPlanner.exception.ResourceNotFoundException;
import htw.team1.studyPlanner.module.entity.StudyModule;
import htw.team1.studyPlanner.module.repository.ModuleRepository;
import htw.team1.studyPlanner.prerequisite.dto.AllPrerequisitesOfModuleResponseDTO;
import htw.team1.studyPlanner.prerequisite.dto.EctsPrerequisiteResponseDTO;
import htw.team1.studyPlanner.prerequisite.dto.EnrollmentPrerequisitesResponseDTO;
import htw.team1.studyPlanner.prerequisite.dto.PlannedChangeDTO;
import htw.team1.studyPlanner.prerequisite.dto.PrerequisiteCheckRequestDTO;
import htw.team1.studyPlanner.prerequisite.dto.PrerequisitePredecessorAndSuccessorResponseDTO;
import htw.team1.studyPlanner.prerequisite.dto.PrerequisiteResponseDTO;
import htw.team1.studyPlanner.prerequisite.entity.EctsPrerequisite;
import htw.team1.studyPlanner.prerequisite.entity.Prerequisite;
import htw.team1.studyPlanner.prerequisite.repository.EctsPrerequisiteRepository;
import htw.team1.studyPlanner.prerequisite.repository.PrerequisiteRepository;
import htw.team1.studyPlanner.semester.entity.Semester;
import htw.team1.studyPlanner.semesterplan.entity.SemesterPlan;
import htw.team1.studyPlanner.semesterplan.repository.SemesterPlanRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PrerequisiteService
{
	private final SemesterPlanRepository semesterPlanRepository;
	private final EnrollmentRepository enrollmentRepository;
	private final EnrollmentStatusService enrollmentStatusService;
	private final PrerequisiteRepository prerequisiteRepository;
	private final ModuleRepository moduleRepository;
	private final EctsPrerequisiteRepository ectsPrerequisiteRepository;

	public PrerequisiteService(SemesterPlanRepository semesterPlanRepository, EnrollmentRepository enrollmentRepository, EnrollmentStatusService enrollmentStatusService, PrerequisiteRepository prerequisiteRepository, ModuleRepository moduleRepository, EctsPrerequisiteRepository ectsPrerequisiteRepository)
	{
		this.semesterPlanRepository = semesterPlanRepository;
		this.enrollmentRepository = enrollmentRepository;
		this.enrollmentStatusService = enrollmentStatusService;
		this.prerequisiteRepository = prerequisiteRepository;
		this.moduleRepository = moduleRepository;
		this.ectsPrerequisiteRepository = ectsPrerequisiteRepository;
	}

	// Alle Voraussetzungen aller Module (fuer den Abhaengigkeitsgraphen)
	public List<PrerequisitePredecessorAndSuccessorResponseDTO> findAllPrerequisites()
	{
		return prerequisiteRepository.findAll().stream()
				.map(PrerequisiteService::prerequisiteToResponse)
				.toList();
	}

	// Alle Voraussetzungen eines Moduls, jeweils mit Status und ob sie fuer den Zielplan erfuellt sind
	@Transactional(readOnly = true)
	public AllPrerequisitesOfModuleResponseDTO findAllPrerequisitesOfModule(Long userId, Long moduleId, Long semesterPlanId)
	{
		StudyModule studyModule = moduleRepository.findById(moduleId)
				.orElseThrow(() -> new ResourceNotFoundException("Modul " + moduleId + " nicht gefunden."));
		String moduleNumber = studyModule.getModuleNumber();

		List<SemesterPlan> plans = semesterPlanRepository.findByUserIdOrderBySemesterStartDateAsc(userId);
		Semester targetSemester = findPlanOrThrow(plans, semesterPlanId).getSemester();
		PrerequisiteChecker checker = new PrerequisiteChecker(loadPlannedModules(userId, plans));

		List<PrerequisiteResponseDTO> predecessorModules =
				prerequisiteRepository.findBySuccessorModule_ModuleNumber(moduleNumber)
						.stream()
						.map(p -> checker.checkModulePrerequisite(p, targetSemester))
						.toList();
		List<EctsPrerequisiteResponseDTO> ectsPrerequisites =
				ectsPrerequisiteRepository
						.findEctsPrerequisitesByStudyModule_ModuleNumber(moduleNumber)
						.stream()
						.map(e -> checker.checkEctsPrerequisite(e, moduleId, targetSemester))
						.toList();

		return new AllPrerequisitesOfModuleResponseDTO(moduleId, moduleNumber, ectsPrerequisites, predecessorModules);
	}

	// Prueft alle Plaene der Studentin so, als waeren die geplanten Aenderungen schon ausgefuehrt. Speichert nichts.
	// Belegungen mit Pruefungsversuch werden nicht geprueft, sie sind schon gelaufen.
	// Ob eine Aenderung erlaubt ist (Plan gesperrt, Modul nicht angeboten, ...), prueft erst der EnrollmentService.
	@Transactional(readOnly = true)
	public List<EnrollmentPrerequisitesResponseDTO> checkPlannedChanges(Long userId, PrerequisiteCheckRequestDTO request)
	{
		if (request == null || request.changes() == null)
		{
			throw new InvalidRequestException("changes fehlt im Request-Body.");
		}

		List<SemesterPlan> plans = semesterPlanRepository.findByUserIdOrderBySemesterStartDateAsc(userId);
		List<PlannedModule> before = loadPlannedModules(userId, plans);
		List<PlannedModule> after = applyChanges(before, request.changes(), plans);

		PrerequisiteChecker checkerBefore = new PrerequisiteChecker(before);
		PrerequisiteChecker checkerAfter = new PrerequisiteChecker(after);
		Map<Long, Semester> semesterBefore = before.stream()
				.collect(Collectors.toMap(PlannedModule::enrollmentId, PlannedModule::semester));

		// Einmal alle Voraussetzungen laden statt pro Modul einzeln
		Map<Long, List<Prerequisite>> prerequisitesByModuleId = prerequisiteRepository.findAll().stream()
				.collect(Collectors.groupingBy(p -> p.getSuccessorModule().getId()));
		Map<Long, List<EctsPrerequisite>> ectsPrerequisitesByModuleId = ectsPrerequisiteRepository.findAll().stream()
				.collect(Collectors.groupingBy(e -> e.getStudyModule().getId()));

		return after.stream()
				.filter(p -> p.status() == EnrollmentStatus.BELEGT)
				.sorted(Comparator.comparing(PlannedModule::startDate).thenComparing(p -> p.module().getModuleNumber()))
				.map(p -> {
					Long moduleId = p.module().getId();
					Semester oldSemester = semesterBefore.get(p.enrollmentId());   // null, wenn neu eingeplant

					return new EnrollmentPrerequisitesResponseDTO(
							p.enrollmentId(),
							p.plan().getId(),
							moduleId,
							p.module().getModuleNumber(),
							p.module().getName(),
							ectsPrerequisitesByModuleId.getOrDefault(moduleId, List.of()).stream()
									.map(e -> compareEctsPrerequisite(e, p, oldSemester, checkerBefore, checkerAfter))
									.toList(),
							prerequisitesByModuleId.getOrDefault(moduleId, List.of()).stream()
									.map(pr -> compareModulePrerequisite(pr, p, oldSemester, checkerBefore, checkerAfter))
									.toList());
				})
				.toList();
	}

	// Stand nach den Aenderungen, mit Vergleich zu vorher: War die notwendige Voraussetzung vorher erfuellt und jetzt nicht mehr?
	private static PrerequisiteResponseDTO compareModulePrerequisite(Prerequisite prerequisite, PlannedModule plannedModule, Semester oldSemester,
																	 PrerequisiteChecker before, PrerequisiteChecker after)
	{
		PrerequisiteResponseDTO result = after.checkModulePrerequisite(prerequisite, plannedModule.semester());
		boolean newlyBroken = prerequisite.getPrerequisiteMode().isRequired()
				&& !result.fulfilled()
				&& oldSemester != null
				&& before.checkModulePrerequisite(prerequisite, oldSemester).fulfilled();
		return result.withNewlyBroken(newlyBroken);
	}

	// Wie compareModulePrerequisite, nur fuer ECTS
	private static EctsPrerequisiteResponseDTO compareEctsPrerequisite(EctsPrerequisite ectsPrerequisite, PlannedModule plannedModule, Semester oldSemester,
																	   PrerequisiteChecker before, PrerequisiteChecker after)
	{
		Long moduleId = plannedModule.module().getId();
		EctsPrerequisiteResponseDTO result = after.checkEctsPrerequisite(ectsPrerequisite, moduleId, plannedModule.semester());
		boolean newlyBroken = ectsPrerequisite.getPrerequisiteMode().isRequired()
				&& !result.fulfilled()
				&& oldSemester != null
				&& before.checkEctsPrerequisite(ectsPrerequisite, moduleId, oldSemester).fulfilled();
		return result.withNewlyBroken(newlyBroken);
	}

	// --- Geplante Aenderungen ---

	// Planungsstand nach den Aenderungen. Der uebergebene Stand bleibt unveraendert.
	private List<PlannedModule> applyChanges(List<PlannedModule> before, List<PlannedChangeDTO> changes, List<SemesterPlan> plans)
	{
		List<PlannedModule> after = new ArrayList<>(before);
		Set<PlannedChangeDTO> plannedModules = new HashSet<>();
		Set<Long> changedEnrollmentIds = new HashSet<>();

		for (PlannedChangeDTO change : changes)
		{
			validateChange(change);
			SemesterPlan targetPlan = change.targetSemesterPlanId() == null
					? null
					: findPlanOrThrow(plans, change.targetSemesterPlanId());

			// Einplanen
			if (change.moduleId() != null)
			{
				if (!plannedModules.add(change))
				{
					throw new InvalidRequestException("Modul " + change.moduleId() + " ist mehrfach fuer denselben Semesterplan angegeben.");
				}
				StudyModule module = moduleRepository.findById(change.moduleId())
						.orElseThrow(() -> new ResourceNotFoundException("Modul " + change.moduleId() + " nicht gefunden."));
				after.add(new PlannedModule(null, module, targetPlan, EnrollmentStatus.BELEGT));
				continue;
			}

			// Verschieben oder Loeschen. Gesucht wird nur in den eigenen Belegungen, fremde geben deshalb auch 404.
			if (!changedEnrollmentIds.add(change.enrollmentId()))
			{
				throw new InvalidRequestException("Belegung " + change.enrollmentId() + " ist mehrfach angegeben.");
			}
			PlannedModule enrollment = before.stream()
					.filter(p -> p.enrollmentId().equals(change.enrollmentId()))
					.findFirst()
					.orElseThrow(() -> new ResourceNotFoundException("Belegung " + change.enrollmentId() + " nicht gefunden."));
			after.remove(enrollment);
			if (targetPlan != null)
			{
				after.add(enrollment.movedTo(targetPlan));
			}
		}
		return after;
	}

	private static void validateChange(PlannedChangeDTO change)
	{
		if (change == null || (change.moduleId() == null) == (change.enrollmentId() == null))
		{
			throw new InvalidRequestException("Jede Aenderung braucht entweder moduleId oder enrollmentId.");
		}
		if (change.moduleId() != null && change.targetSemesterPlanId() == null)
		{
			throw new InvalidRequestException("Zum Einplanen fehlt targetSemesterPlanId.");
		}
	}

	// --- Daten laden ---

	// Sucht den Zielplan in den eigenen Plaenen. Fremde Plaene sind nicht dabei und geben deshalb auch 404.
	private static SemesterPlan findPlanOrThrow(List<SemesterPlan> plans, Long semesterPlanId)
	{
		return plans.stream()
				.filter(p -> p.getId().equals(semesterPlanId))
				.findFirst()
				.orElseThrow(() -> new ResourceNotFoundException("Semesterplan " + semesterPlanId + " nicht gefunden."));
	}

	// Alle Belegungen der Studentin mit Semester und Status
	private List<PlannedModule> loadPlannedModules(Long userId, List<SemesterPlan> plans)
	{
		List<Enrollment> enrollments = enrollmentRepository.findBySemesterPlanIn(plans);
		Map<Long, EnrollmentStatus> statusByEnrollmentId = enrollmentStatusService.getStatusByEnrollmentId(userId, enrollments);

		return enrollments.stream()
				.map(e -> PlannedModule.of(e, statusByEnrollmentId.get(e.getId())))
				.toList();
	}

	// --- Mapper ---

	public static PrerequisitePredecessorAndSuccessorResponseDTO prerequisiteToResponse(Prerequisite prerequisite)
	{
		return new PrerequisitePredecessorAndSuccessorResponseDTO(
				prerequisite.getId(),
				prerequisite.getPredecessorModule().getId(),
				prerequisite.getPredecessorModule().getModuleNumber(),
				prerequisite.getSuccessorModule().getId(),
				prerequisite.getSuccessorModule().getModuleNumber(),
				prerequisite.getPrerequisiteMode()
		);
	}
}