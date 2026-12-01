package htw.team1.studyPlanner.semesterplan.controller;

import htw.team1.studyPlanner.semesterplan.dto.SemesterPlanRequestDTO;
import htw.team1.studyPlanner.semesterplan.dto.SemesterPlanResponseDTO;
import htw.team1.studyPlanner.semesterplan.service.SemesterPlanService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/semesterplans")
public class SemesterPlanController
{

    // Logger fuer Meldungen in der Konsole
    private final Logger LOG = LoggerFactory.getLogger(getClass());

    private final SemesterPlanService semesterPlanService;

    public SemesterPlanController(SemesterPlanService semesterPlanService)
    {
        this.semesterPlanService = semesterPlanService;
    }

    // POST /semesterplans - legt einen leeren Semesterplan an ("Semester hinzufuegen")
    // Body optional: ohne semesterId das Semester nach dem letzten Plan (bzw. das aktuelle),
    // mit semesterId genau dieses Semester (z. B. eine Luecke wieder fuellen).
    // 201 Created | 404 Semester unbekannt (nur mit semesterId) | 409 Plan existiert schon
    @PostMapping
    public ResponseEntity<SemesterPlanResponseDTO> createSemesterPlan(
            @AuthenticationPrincipal Long userId,
            @RequestBody(required = false) SemesterPlanRequestDTO request)
    {
        LOG.info("Semesterplan wird angelegt (semesterId: {})",
                request != null && request.semesterId() != null ? request.semesterId() : "naechstes Semester");

        SemesterPlanResponseDTO plan = this.semesterPlanService.createSemesterPlan(userId, request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(plan);

    }

    // GET /semesterplans - laedt alle Semesterplaene der Studentin mit ihren Modulen.
    // Fehlende Semester zwischen erstem und letztem Plan kommen als Luecke (id null, modules leer).
    // 200 OK (leere Liste, wenn es keine Plaene gibt)
    @GetMapping
    public ResponseEntity<List<SemesterPlanResponseDTO>> getUserSemesterPlans(@AuthenticationPrincipal Long userId)
    {
        LOG.info("Alle Semesterplaene des Users werden abgerufen");

        List<SemesterPlanResponseDTO> plans = this.semesterPlanService.getSemesterPlans(userId);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(plans);
    }

    // DELETE /semesterplans/{semesterPlanId} - entfernt einen leeren Semesterplan (letzter oder mittlerer)
    // 204 No Content | 404 Plan unbekannt | 409 Plan enthaelt noch Module
    @DeleteMapping("/{semesterPlanId}")
    public ResponseEntity<Void> deleteSemesterPlan(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long semesterPlanId)
    {
        LOG.info("Semesterplan {} wird entfernt", semesterPlanId);

        this.semesterPlanService.deleteSemesterPlan(userId, semesterPlanId);
        return ResponseEntity
                .noContent()
                .build();
    }
}
