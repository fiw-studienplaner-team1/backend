package htw.team1.studyPlanner.prerequisite.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import htw.team1.studyPlanner.enrollment.entity.Enrollment;
import htw.team1.studyPlanner.enrollment.repository.EnrollmentRepository;
import htw.team1.studyPlanner.enrollment.service.EnrollmentStatusService;
import htw.team1.studyPlanner.enums.EnrollmentStatus;
import htw.team1.studyPlanner.enums.PrerequisiteMode;
import htw.team1.studyPlanner.exception.ResourceNotFoundException;
import htw.team1.studyPlanner.module.entity.StudyModule;
import htw.team1.studyPlanner.module.repository.ModuleRepository;
import htw.team1.studyPlanner.prerequisite.dto.AllPrerequisitesOfModuleResponseDTO;
import htw.team1.studyPlanner.prerequisite.dto.EctsPrerequisiteResponseDTO;
import htw.team1.studyPlanner.prerequisite.dto.PrerequisitePredecessorAndSuccessorResponseDTO;
import htw.team1.studyPlanner.prerequisite.dto.PrerequisiteResponseDTO;
import htw.team1.studyPlanner.prerequisite.entity.EctsPrerequisite;
import htw.team1.studyPlanner.prerequisite.entity.Prerequisite;
import htw.team1.studyPlanner.prerequisite.repository.EctsPrerequisiteRepository;
import htw.team1.studyPlanner.prerequisite.repository.PrerequisiteRepository;
import htw.team1.studyPlanner.semesterplan.entity.SemesterPlan;
import htw.team1.studyPlanner.semesterplan.repository.SemesterPlanRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PrerequisiteService
{
	//TODO: Durch die eingeloggte Studentin ersetzen, sobald der Login fertig ist
	private static final Long TEST_STUDENT_ID = 1L;

	private final SemesterPlanRepository semesterPlanRepository;
	private final EnrollmentRepository enrollmentRepository;
	private final EnrollmentStatusService enrollmentStatusService;
	private final PrerequisiteRepository prerequisiteRepository;
	private final ModuleRepository moduleRepository;
	private final EctsPrerequisiteRepository ectsPrerequisiteRepository;

	// Alles, was die Pruefung ueber den Plan der Studentin wissen muss
	private record StudentPlanData(
			SemesterPlan targetPlan,                              // Plan, in den das Modul eingeplant werden soll
			List<Enrollment> enrollments,                         // alle Belegungen der Studentin
			Map<Long, EnrollmentStatus> statusByEnrollmentId)     // Status jeder Belegung
	{
	}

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
	public AllPrerequisitesOfModuleResponseDTO findAllPrerequisitesOfModule(Long moduleId, Long semesterPlanId)
	{
		StudyModule studyModule = moduleRepository.findById(moduleId)
				.orElseThrow(() -> new ResourceNotFoundException("Modul " + moduleId + " nicht gefunden."));
		String moduleNumber = studyModule.getModuleNumber();

		StudentPlanData studentPlanData = loadStudentPlanData(semesterPlanId);

		List<PrerequisiteResponseDTO> predecessorModules =
				prerequisiteRepository.findBySuccessorModule_ModuleNumber(moduleNumber)
						.stream()
						.map(p -> predecessorToResponse(p, studentPlanData))
						.toList();
		List<EctsPrerequisiteResponseDTO> ectsPrerequisites =
				ectsPrerequisiteRepository
						.findEctsPrerequisitesByStudyModule_ModuleNumber(moduleNumber)
						.stream()
						.map(e -> ectsPrerequisiteToResponse(e, moduleId, studentPlanData))
						.toList();

		return new AllPrerequisitesOfModuleResponseDTO(moduleId, moduleNumber, ectsPrerequisites, predecessorModules);
	}

	// --- Daten laden ---

	// Laedt Plaene, Belegungen und deren Status der Studentin und sucht den Zielplan heraus
	private StudentPlanData loadStudentPlanData(Long semesterPlanId)
	{
		List<SemesterPlan> plans = semesterPlanRepository.findByUserIdOrderBySemesterStartDateAsc(TEST_STUDENT_ID);

		SemesterPlan targetPlan = plans.stream()
				.filter(p -> p.getId().equals(semesterPlanId))
				.findFirst()
				.orElseThrow(() -> new ResourceNotFoundException("Semesterplan " + semesterPlanId + " nicht gefunden."));

		List<Enrollment> enrollments = enrollmentRepository.findBySemesterPlanIn(plans);
		Map<Long, EnrollmentStatus> statusByEnrollmentId = enrollmentStatusService.getStatusByEnrollmentId(enrollments);

		return new StudentPlanData(targetPlan, enrollments, statusByEnrollmentId);
	}

	// --- Pruefung ---

	// Status eines Moduls bei der Studentin, ueber alle seine Belegungen zusammengefasst
	private static EnrollmentStatus moduleStatusOf(Long moduleId, StudentPlanData data)
	{
		List<EnrollmentStatus> statuses = data.enrollments().stream()
				.filter(e -> moduleOf(e).getId().equals(moduleId))
				.map(e -> data.statusByEnrollmentId().get(e.getId()))
				.toList();

		if (statuses.contains(EnrollmentStatus.BESTANDEN)) return EnrollmentStatus.BESTANDEN;
		if (statuses.contains(EnrollmentStatus.BELEGT)) return EnrollmentStatus.BELEGT;
		if (statuses.contains(EnrollmentStatus.NICHT_BESTANDEN)) return EnrollmentStatus.NICHT_BESTANDEN;
		return EnrollmentStatus.OFFEN;
	}

	// Modul-Voraussetzung erfuellt, wenn eine Belegung des Vorgaengers bestanden ist
	// oder vor dem Zielsemester belegt ist (bzw. im selben, wenn der Modus das erlaubt)
	private static boolean isModulePrerequisiteFulfilled(Prerequisite prerequisite, StudentPlanData data)
	{
		Long predecessorId = prerequisite.getPredecessorModule().getId();
		boolean sameSemesterAllowed = isSameSemesterAllowed(prerequisite.getPrerequisiteMode());

		return data.enrollments().stream()
				.filter(e -> moduleOf(e).getId().equals(predecessorId))
				.anyMatch(e -> {
					EnrollmentStatus status = data.statusByEnrollmentId().get(e.getId());
					if (status == EnrollmentStatus.BESTANDEN) return true;
					if (status != EnrollmentStatus.BELEGT) return false;
					return countsBeforeTarget(e, data, sameSemesterAllowed);
				});
	}

	// Summe der ECTS aus bestandenen und belegten Modulen vor dem Zielsemester
	// (bzw. inkl. Zielsemester, wenn der Modus das erlaubt). Das gepruefte Modul selbst zaehlt nicht mit,
	// und jedes Modul zaehlt nur einmal, auch wenn es mehrere Belegungen hat.
	private static int achievedEcts(Long checkedModuleId, boolean sameSemesterAllowed, StudentPlanData data)
	{
		return data.enrollments().stream()
				.filter(e -> {
					EnrollmentStatus status = data.statusByEnrollmentId().get(e.getId());
					return status == EnrollmentStatus.BESTANDEN || status == EnrollmentStatus.BELEGT;
				})
				.filter(e -> countsBeforeTarget(e, data, sameSemesterAllowed))
				.map(PrerequisiteService::moduleOf)
				.filter(m -> !m.getId().equals(checkedModuleId))
				.collect(Collectors.toMap(StudyModule::getId, StudyModule::getEcts, (a, b) -> a))
				.values().stream()
				.mapToInt(Integer::intValue)
				.sum();
	}

	// Liegt die Belegung vor dem Zielsemester (bzw. im selben, wenn erlaubt)?
	private static boolean countsBeforeTarget(Enrollment enrollment, StudentPlanData data, boolean sameSemesterAllowed)
	{
		LocalDate start = enrollment.getSemesterPlan().getSemester().getStartDate();
		LocalDate targetStart = data.targetPlan().getSemester().getStartDate();
		return start.isBefore(targetStart) || (sameSemesterAllowed && start.isEqual(targetStart));
	}

	private static boolean isSameSemesterAllowed(PrerequisiteMode mode)
	{
		return mode == PrerequisiteMode.NOTWENDIG_ABER_IM_SELBEN_SEMESTER_ERLAUBT;
	}

	private static StudyModule moduleOf(Enrollment enrollment)
	{
		return enrollment.getModuleOffering().getModule();
	}

	// --- Mapper ---

	private static PrerequisiteResponseDTO predecessorToResponse(Prerequisite prerequisite, StudentPlanData data)
	{
		StudyModule predecessor = prerequisite.getPredecessorModule();
		return new PrerequisiteResponseDTO(
				predecessor.getId(),
				predecessor.getModuleNumber(),
				prerequisite.getPrerequisiteMode(),
				predecessor.getName(),
				moduleStatusOf(predecessor.getId(), data),
				isModulePrerequisiteFulfilled(prerequisite, data));
	}

	private static EctsPrerequisiteResponseDTO ectsPrerequisiteToResponse(EctsPrerequisite ectsPrerequisite, Long checkedModuleId, StudentPlanData data)
	{
		boolean sameSemesterAllowed = isSameSemesterAllowed(ectsPrerequisite.getPrerequisiteMode());
		int achieved = achievedEcts(checkedModuleId, sameSemesterAllowed, data);

		return new EctsPrerequisiteResponseDTO(
				ectsPrerequisite.getMinimumEcts(),
				ectsPrerequisite.getPrerequisiteMode(),
				achieved,
				achieved >= ectsPrerequisite.getMinimumEcts());
	}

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