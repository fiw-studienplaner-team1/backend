package htw.team1.studyPlanner.prerequisite.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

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

	public PrerequisiteService(PrerequisiteRepository prerequisiteRepository, ModuleRepository moduleRepository)
	{
		this.prerequisiteRepository = prerequisiteRepository;
		this.moduleRepository = moduleRepository;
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

	private void requireModule(String moduleNumber) {
		if (!moduleRepository.existsByModuleNumber(moduleNumber)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Modul " + moduleNumber + " wurde nicht gefunden.");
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
}
