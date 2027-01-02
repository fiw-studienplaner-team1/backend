package htw.team1.studyPlanner.prerequisite.controller;

import java.util.List;

import htw.team1.studyPlanner.prerequisite.dto.AllPrerequisitesOfModuleResponseDTO;
import htw.team1.studyPlanner.prerequisite.dto.EnrollmentPrerequisitesResponseDTO;
import htw.team1.studyPlanner.prerequisite.dto.PrerequisiteCheckRequestDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import htw.team1.studyPlanner.prerequisite.dto.PrerequisitePredecessorAndSuccessorResponseDTO;
import htw.team1.studyPlanner.prerequisite.service.PrerequisiteService;

@RestController
public class PrerequisiteController {
	
    private final Logger LOG = LoggerFactory.getLogger(getClass());
	
	private final PrerequisiteService prerequisiteService;
	
	public PrerequisiteController(PrerequisiteService prerequisiteService)
	{
		this.prerequisiteService = prerequisiteService;
	}
	
	@GetMapping("/prerequisites")
	public ResponseEntity<List<PrerequisitePredecessorAndSuccessorResponseDTO>> getAllPrerequisites()
	{
		LOG.info("Alle vorausgesetzen Module von allen Modulen werden geladen");
		
		List<PrerequisitePredecessorAndSuccessorResponseDTO> prerequisites = this.prerequisiteService.findAllPrerequisites();
		return ResponseEntity.status(HttpStatus.OK)
				.body(prerequisites);
	}

	@GetMapping("/prerequisites/{moduleId}")
	public ResponseEntity<AllPrerequisitesOfModuleResponseDTO> getAllPrerequisitesOfModule(@AuthenticationPrincipal Long userId,
																										   @PathVariable Long moduleId,
																						   @RequestParam Long semesterPlanId)
	{
		LOG.info("Alle Voraussetzungen von diesem Modul {} werden geladen", moduleId);

		AllPrerequisitesOfModuleResponseDTO allPrerequisites = this.prerequisiteService.findAllPrerequisitesOfModule(userId, moduleId, semesterPlanId);
		return ResponseEntity.status(HttpStatus.OK)
				.body(allPrerequisites);
	}

	// POST /prerequisites/check - prueft alle Plaene der Studentin mit geplanten Aenderungen, speichert nichts
	// 200 OK | 400 Aenderung unvollstaendig oder doppelt | 404 Plan, Belegung oder Modul unbekannt oder fremd
	@PostMapping("/prerequisites/check")
	public ResponseEntity<List<EnrollmentPrerequisitesResponseDTO>> checkPlannedChanges(@AuthenticationPrincipal Long userId,
																						 @RequestBody PrerequisiteCheckRequestDTO request)
	{
		LOG.info("Voraussetzungen aller Semesterplaene werden geprueft");

		return ResponseEntity.ok(this.prerequisiteService.checkPlannedChanges(userId, request));
	}
}
