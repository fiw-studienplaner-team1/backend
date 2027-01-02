package htw.team1.studyPlanner.semesterplan.controller;

import htw.team1.studyPlanner.semesterplan.dto.SemesterPlanRequestDTO;
import htw.team1.studyPlanner.semesterplan.dto.SemesterPlanResponseDTO;
import htw.team1.studyPlanner.enrollment.dto.ClearEnrollmentsResponseDTO;
import htw.team1.studyPlanner.semesterplan.dto.LockSemesterPlanRequestDTO;
import htw.team1.studyPlanner.semesterplan.dto.SemesterPlanTargetEctsRequestDTO;
import htw.team1.studyPlanner.semesterplan.dto.SemesterPlanTypeRequestDTO;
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
    // 201 Created | 400 Semester vor dem Studienbeginn (nur mit semesterId)
    // | 404 Semester unbekannt (nur mit semesterId) | 409 Plan existiert schon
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

    // POST /semesterplans/start-plans - legt ab dem Startsemester alle Semesterplaene an
    // (mindestens die Regelstudienzeit, bei laengerem Studium bis zum aktuellen Semester).
    // Mehrfach aufrufbar, vorhandene Plaene werden uebersprungen. Kein Body.
    // 200 OK statt 201: Es kann auch nichts neu entstehen; zurueck kommen immer alle Plaene wie beim GET.
    // Achtung: Fehlende Plaene werden immer ergaenzt, auch bewusst geloeschte. Das Frontend soll den
    // Endpunkt deshalb nur aufrufen, wenn GET /semesterplans eine leere Liste liefert.
    // 200 OK | 401 nicht angemeldet | 404 Konto ohne Studierendenprofil
    @PostMapping("/start-plans")
    public ResponseEntity<List<SemesterPlanResponseDTO>> createStartPlans(@AuthenticationPrincipal Long userId)
    {
        LOG.info("Startplaene werden angelegt");

        List<SemesterPlanResponseDTO> plans = this.semesterPlanService.createStartPlans(userId);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(plans);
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

    // PUT /semesterplans/{semesterPlanId}/locked - sperrt oder entsperrt einen Semesterplan
    // 200 OK | 404 Plan unbekannt | 400 Body fehlt/ungueltig
    @PutMapping("/{semesterPlanId}/locked")
    public ResponseEntity<SemesterPlanResponseDTO> setLocked(@AuthenticationPrincipal Long userId,
                                                             @PathVariable Long semesterPlanId,
                                                             @RequestBody LockSemesterPlanRequestDTO request)
    {
        LOG.info("Sperrstatus von Semesterplan {} wird gesetzt: {}", semesterPlanId,
                request != null ? request.locked() : null);

        SemesterPlanResponseDTO plan = this.semesterPlanService.setLocked(userId, semesterPlanId, request);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(plan);
    }

    // PUT /semesterplans/locked - sperrt oder entsperrt alle Semesterplaene auf einmal
    // Zurueck kommen alle Plaene wie beim GET (leere Liste, wenn es keine gibt).
    // 200 OK | 400 Body fehlt/ungueltig | 401 nicht angemeldet
    @PutMapping("/locked")
    public ResponseEntity<List<SemesterPlanResponseDTO>> setAllLocked(@AuthenticationPrincipal Long userId,
                                                                      @RequestBody LockSemesterPlanRequestDTO request)
    {
        LOG.info("Sperrstatus aller Semesterplaene wird gesetzt: {}", request.locked());

        return ResponseEntity.ok(this.semesterPlanService.setAllLocked(userId, request));
    }

    // PUT /semesterplans/{semesterPlanId}/semester-plan-type - kennzeichnet einen Semesterplan
    // als regulaeres, Urlaubs- oder Auslandssemester
    // 200 OK | 400 Typ fehlt/ungueltig | 404 Plan unbekannt | 409 Plan gesperrt oder URLAUB mit Modulen
    @PutMapping("/{semesterPlanId}/semester-plan-type")
    public ResponseEntity<SemesterPlanResponseDTO> setSemesterPlanType(@AuthenticationPrincipal Long userId,
                                                                       @PathVariable Long semesterPlanId,
                                                                       @RequestBody SemesterPlanTypeRequestDTO request)
    {
        LOG.info("Typ von Semesterplan {} wird gesetzt: {}", semesterPlanId, request.semesterPlanType());

        SemesterPlanResponseDTO plan = this.semesterPlanService.setSemesterPlanType(userId, semesterPlanId, request);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(plan);
    }

    // PUT /semesterplans/{semesterPlanId}/target-ects - setzt das eigene ECTS-Ziel eines Semesterplans
    // null setzt es zurueck, dann gilt das allgemeine Ziel. Auch bei gesperrten Plaenen erlaubt.
    // 200 OK | 400 Body fehlt oder Wert nicht zwischen 0 und 50 | 401 nicht angemeldet | 404 Plan unbekannt
    @PutMapping("/{semesterPlanId}/target-ects")
    public ResponseEntity<SemesterPlanResponseDTO> setTargetEcts(@AuthenticationPrincipal Long userId,
                                                                 @PathVariable Long semesterPlanId,
                                                                 @RequestBody SemesterPlanTargetEctsRequestDTO request)
    {
        LOG.info("ECTS-Ziel von Semesterplan {} wird gesetzt", semesterPlanId);

        return ResponseEntity.ok(this.semesterPlanService.setTargetEcts(userId, semesterPlanId, request));
    }

    // POST /semesterplans/clear-enrollments - entfernt in allen ungesperrten Plaenen der Studentin
    // alle Belegungen ohne Pruefungsversuch. Gesperrte Plaene und Belegungen mit Pruefungsversuch
    // bleiben unangetastet, geleerte Plaene bleiben als leere Plaene bestehen.
    // 200 OK (auch wenn nichts zu entfernen war)
    @PostMapping("/clear-enrollments")
    public ResponseEntity<ClearEnrollmentsResponseDTO> clearEnrollments(@AuthenticationPrincipal Long userId)
    {
        LOG.info("Alle ungeschuetzten Module aus ungesperrten Semesterplaenen werden entfernt");

        ClearEnrollmentsResponseDTO result = this.semesterPlanService.clearEnrollments(userId);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(result);
    }


}
