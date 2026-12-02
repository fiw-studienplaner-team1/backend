package htw.team1.studyPlanner.examattempt.dto;

import htw.team1.studyPlanner.enums.ExamStatus;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ExamAttemptRequestDTO(@NotNull Integer attemptNumber,
                                    BigDecimal grade,
                                    Boolean passed) { }
