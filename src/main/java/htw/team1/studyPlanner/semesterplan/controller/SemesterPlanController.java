package htw.team1.studyPlanner.semesterplan.controller;

import htw.team1.studyPlanner.semesterplan.dto.SemesterPlanRequestDTO;
import htw.team1.studyPlanner.semesterplan.dto.SemesterPlanResponseDTO;
import htw.team1.studyPlanner.semesterplan.service.SemesterPlanService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/semesterplans")
public class SemesterPlanController
{

    // Logger fuer Meldungen in der Konsole
    private final Logger LOG = LoggerFactory.getLogger(getClass());

    private final SemesterPlanService semesterPlanService;

    public SemesterPlanController(SemesterPlanService semesterPlanService) {
        this.semesterPlanService = semesterPlanService;
    }

    // POST /semesterplans - legt einen leeren Semesterplan im angegebenen Semester an
    // 201 Created | 404 Semester unbekannt | 409 Plan existiert schon
    @PostMapping
    public ResponseEntity<SemesterPlanResponseDTO> createSemesterPlan(@RequestBody SemesterPlanRequestDTO request) {
        LOG.info("Semesterplan fuer Semester {} wird angelegt", request.semesterId());

        SemesterPlanResponseDTO plan = this.semesterPlanService.createSemesterPlan(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(plan);

    }
    // GET /semesterplans - laedt alle Semesterplaene der Test-Studentin mit ihren Modulen
    // 200 OK (leere Liste, wenn es keine Plaene gibt)
    @GetMapping
    public ResponseEntity<List<SemesterPlanResponseDTO>> getAllSemesterPlans() {
        LOG.info("Alle Semesterplaene werden abgerufen");

        List<SemesterPlanResponseDTO> plans = this.semesterPlanService.getSemesterPlans();
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(plans);
    }
}
