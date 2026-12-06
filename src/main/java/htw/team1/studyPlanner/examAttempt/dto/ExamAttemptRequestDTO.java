package htw.team1.studyPlanner.examAttempt.dto;


import java.math.BigDecimal;

public record ExamAttemptRequestDTO(
                                    BigDecimal grade,
                                    Boolean passed) { }
