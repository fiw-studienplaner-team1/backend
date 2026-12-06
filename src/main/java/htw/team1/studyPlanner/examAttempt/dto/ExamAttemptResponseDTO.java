package htw.team1.studyPlanner.examattempt.dto;

import htw.team1.studyPlanner.enums.ExamStatus;

import java.math.BigDecimal;

public record ExamAttemptResponseDTO(Long id,
                                     Long enrollmentId,
                                     Integer attemptNumber,
                                     BigDecimal grade,
                                     Boolean passed,
                                     ExamStatus status) { }
