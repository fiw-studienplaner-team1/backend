package htw.team1.studyPlanner.prerequisite.service;

import java.util.List;
import java.util.Map;

import htw.team1.studyPlanner.enrollment.entity.Enrollment;
import htw.team1.studyPlanner.enrollment.repository.EnrollmentRepository;
import htw.team1.studyPlanner.enrollment.service.EnrollmentStatusService;
import htw.team1.studyPlanner.enums.EnrollmentStatus;
import htw.team1.studyPlanner.exception.ResourceNotFoundException;
import htw.team1.studyPlanner.module.entity.StudyModule;
import htw.team1.studyPlanner.module.repository.ModuleRepository;
import htw.team1.studyPlanner.prerequisite.dto.AllPrerequisitesOfModuleResponseDTO;
import htw.team1.studyPlanner.prerequisite.dto.EctsPrerequisiteResponseDTO;
import htw.team1.studyPlanner.prerequisite.dto.PrerequisitePredecessorAndSuccessorResponseDTO;
import htw.team1.studyPlanner.prerequisite.dto.PrerequisiteResponseDTO;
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