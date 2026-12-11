package htw.team1.studyPlanner.examAttempt.controller;

import htw.team1.studyPlanner.enums.Grade;
import htw.team1.studyPlanner.examAttempt.dto.ExamAttemptRequestDTO;
import htw.team1.studyPlanner.examAttempt.dto.ExamAttemptResponseDTO;
import htw.team1.studyPlanner.examAttempt.dto.ModuleExamOverviewDTO;
import htw.team1.studyPlanner.examAttempt.service.ExamAttemptService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping
public class ExamAttemptController {
    private static final Logger LOG= LoggerFactory.getLogger(ExamAttemptController.class);

    private final ExamAttemptService examAttemptService;

    public ExamAttemptController(ExamAttemptService examAttemptService) {
        this.examAttemptService = examAttemptService;
    }

    @GetMapping("/exam-attempts/by-module")
    public ResponseEntity<List<ModuleExamOverviewDTO>> getExamAttemptsByModule(@AuthenticationPrincipal Long userId) {
        LOG.info("Alle Pruefungsversuche der Studentin gruppiert nach Modul werden abgerufen");
        List<ModuleExamOverviewDTO> attempts = this.examAttemptService.getExamAttemptsByModule(userId);
        return ResponseEntity.ok(attempts);
    }



    @PostMapping("/semesterplans/{semesterPlanId}/enrollments/{enrollmentId}/exam-attempts")
    public ResponseEntity<ExamAttemptResponseDTO> createExamAttempt(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long semesterPlanId,
            @PathVariable Long enrollmentId,
            @RequestBody ExamAttemptRequestDTO request) {
        LOG.info("Neuer Pruefungsversuch fuer Belegung {} im Semesterplan {} wird angelegt", enrollmentId, semesterPlanId);
        ExamAttemptResponseDTO created = this.examAttemptService.createExamAttempt(userId, semesterPlanId, enrollmentId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/exam-attempts/{id}")
    public ResponseEntity<ExamAttemptResponseDTO> updateExamAttempt(@AuthenticationPrincipal Long userId,
                                                                    @PathVariable Long id,
                                                                    @RequestBody ExamAttemptRequestDTO request) {
        LOG.info("Pruefungsversuch {} wird aktualisiert", id);
        ExamAttemptResponseDTO updated = this.examAttemptService.updateExamAttempt(userId, id, request);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/exam-attempts/{id}")
    public ResponseEntity<Void> deleteExamAttempt(@AuthenticationPrincipal Long userId, @PathVariable Long id) {
        LOG.info("Pruefungsversuch {} wird geloescht", id);
        this.examAttemptService.deleteExamAttempt(userId, id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/grades")
    public ResponseEntity<List<BigDecimal>> getGrades() {
        return ResponseEntity.ok(Arrays.stream(Grade.values()).map(Grade::getValue).toList());
    }

}