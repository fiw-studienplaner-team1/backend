package htw.team1.studyPlanner.prerequisite.service;

import java.util.List;

import htw.team1.studyPlanner.module.entity.StudyModule;
import htw.team1.studyPlanner.prerequisite.dto.AllPrerequisitesOfModuleResponseDTO;
import htw.team1.studyPlanner.prerequisite.dto.EctsPrerequisiteResponseDTO;
import htw.team1.studyPlanner.prerequisite.entity.EctsPrerequisite;
import htw.team1.studyPlanner.prerequisite.repository.EctsPrerequisiteRepository;
import org.springframework.stereotype.Service;

import htw.team1.studyPlanner.exception.ResourceNotFoundException;
import htw.team1.studyPlanner.module.repository.ModuleRepository;
import htw.team1.studyPlanner.prerequisite.dto.PrerequisitePredecessorAndSuccessorResponseDTO;
import htw.team1.studyPlanner.prerequisite.dto.PrerequisiteResponseDTO;
import htw.team1.studyPlanner.prerequisite.entity.Prerequisite;
import htw.team1.studyPlanner.prerequisite.repository.PrerequisiteRepository;

@Service
public class PrerequisiteService
{
	private final PrerequisiteRepository prerequisiteRepository;
	private final ModuleRepository moduleRepository;
	private final EctsPrerequisiteRepository ectsPrerequisiteRepository;

	public PrerequisiteService(
			PrerequisiteRepository prerequisiteRepository,
			ModuleRepository moduleRepository,
			EctsPrerequisiteRepository ectsPrerequisiteRepository)
	{
		this.prerequisiteRepository = prerequisiteRepository;
		this.moduleRepository = moduleRepository;
		this.ectsPrerequisiteRepository = ectsPrerequisiteRepository;
	}
	
	public List<PrerequisiteResponseDTO> findAllPredecessors(String moduleNumber) {
		requireModule(moduleNumber);
		return prerequisiteRepository.findBySuccessorModule_ModuleNumber(moduleNumber).stream()
				.map(PrerequisiteService::predecessorToResponse)
				.toList();
	}
	
	public List<PrerequisiteResponseDTO> findAllSuccessors(String moduleNumber) {
		requireModule(moduleNumber);
		return prerequisiteRepository.findByPredecessorModule_ModuleNumber(moduleNumber).stream()
				.map(PrerequisiteService::successorToResponse)
				.toList();
	}
	
	public List<PrerequisitePredecessorAndSuccessorResponseDTO> findAllPrerequisites()
	{
		return prerequisiteRepository.findAll().stream()
				.map(PrerequisiteService::prerequisiteToResponse)
				.toList();
	}

	public AllPrerequisitesOfModuleResponseDTO findAllPrerequisitesOfModule(Long moduleId)
	{
		StudyModule studyModule = moduleRepository.findById(moduleId)
				.orElseThrow(() -> new ResourceNotFoundException("Modul " + moduleId + " nicht gefunden."));

		String moduleNumber = studyModule.getModuleNumber();
		List<PrerequisiteResponseDTO> predecessorModules = findAllPredecessors(moduleNumber);
		List<EctsPrerequisiteResponseDTO> ectsPrerequisites =
				ectsPrerequisiteRepository
						.findEctsPrerequisitesByStudyModule_ModuleNumber(moduleNumber)
						.stream()
						.map(PrerequisiteService::ectsPrerequisiteToResponse)
						.toList();

		return new AllPrerequisitesOfModuleResponseDTO(moduleId, moduleNumber, ectsPrerequisites,predecessorModules);
	}

	private void requireModule(String moduleNumber) {
		if (!moduleRepository.existsByModuleNumber(moduleNumber)) {
			throw new ResourceNotFoundException("Modul " + moduleNumber + " wurde nicht gefunden.");
		}
	}
	
	public static PrerequisiteResponseDTO predecessorToResponse(Prerequisite prerequisite)
	{
		return new PrerequisiteResponseDTO(
				prerequisite.getPredecessorModule().getId(),
				prerequisite.getPredecessorModule().getModuleNumber(),
				prerequisite.getPrerequisiteMode());
	}
	
	public static PrerequisiteResponseDTO successorToResponse(Prerequisite prerequisite)
	{
		return new PrerequisiteResponseDTO(
				prerequisite.getSuccessorModule().getId(),
				prerequisite.getSuccessorModule().getModuleNumber(),
				prerequisite.getPrerequisiteMode());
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

	public static EctsPrerequisiteResponseDTO ectsPrerequisiteToResponse(EctsPrerequisite ectsPrerequisite)
	{
		return new EctsPrerequisiteResponseDTO(
				ectsPrerequisite.getMinimumEcts(),
				ectsPrerequisite.getPrerequisiteMode()
		);
	}
}
