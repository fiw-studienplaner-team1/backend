package htw.team1.studyPlanner.examattempt.dto;

import java.math.BigDecimal;

public record ExamAttemptUpdateDTO(BigDecimal grade,
                                   Boolean passed) { }
