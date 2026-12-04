package htw.team1.studyPlanner.examattempt.controller;

import htw.team1.studyPlanner.examattempt.dto.ExamAttemptRequestDTO;
import htw.team1.studyPlanner.examattempt.dto.ExamAttemptResponseDTO;
import htw.team1.studyPlanner.examattempt.dto.ExamAttemptUpdateDTO;
import htw.team1.studyPlanner.examattempt.dto.ModuleAttemptsResponseDTO;
import htw.team1.studyPlanner.examattempt.service.ExamAttemptService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping
public class ExamAttemptController {
    private static final Logger LOG= LoggerFactory.getLogger(ExamAttemptController.class);
    @Autowired
    private final ExamAttemptService examAttemptService;

    public ExamAttemptController(ExamAttemptService examAttemptService) {
        this.examAttemptService = examAttemptService;
    }

    @GetMapping("/exam-attempts")
    public ResponseEntity<List<ModuleAttemptsResponseDTO>> getAllExamAttempts() {
        LOG.info("Alle Pruefungsversuche der Studentin werden abgerufen");
        List<ModuleAttemptsResponseDTO> attempts = this.examAttemptService.getAllExamAttempts();
        return ResponseEntity.ok(attempts);
    }

    @GetMapping("/enrollments/{enrollmentId}/exam-attempts")
    public ResponseEntity<ModuleAttemptsResponseDTO> getExamAttempts(@PathVariable Long enrollmentId) {
        LOG.info("Pruefungsversuche fuer Belegung {} werden abgerufen", enrollmentId);
        ModuleAttemptsResponseDTO response = this.examAttemptService.getExamAttemptsForEnrollment(enrollmentId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/enrollments/{enrollmentId}/exam-attempts")
    public ResponseEntity<ExamAttemptResponseDTO> createExamAttempt(@PathVariable Long enrollmentId,
                                                                    @RequestBody ExamAttemptRequestDTO request) {
        LOG.info("Neuer Pruefungsversuch fuer Belegung {} wird angelegt", enrollmentId);
        ExamAttemptResponseDTO created = this.examAttemptService.createExamAttempt(enrollmentId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/exam-attempts/{id}")
    public ResponseEntity<ExamAttemptResponseDTO> updateExamAttempt(@PathVariable Long id,
                                                                    @RequestBody ExamAttemptUpdateDTO request) {
        LOG.info("Pruefungsversuch {} wird aktualisiert", id);
        ExamAttemptResponseDTO updated = this.examAttemptService.updateExamAttempt(id, request);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/exam-attempts/{id}")
    public ResponseEntity<Void> deleteExamAttempt(@PathVariable Long id) {
        LOG.info("Pruefungsversuch {} wird geloescht", id);
        this.examAttemptService.deleteExamAttempt(id);
        return ResponseEntity.noContent().build();
    }

}
