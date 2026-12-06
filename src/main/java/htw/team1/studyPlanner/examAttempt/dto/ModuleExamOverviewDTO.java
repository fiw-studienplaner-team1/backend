package htw.team1.studyPlanner.examAttempt.dto;

import htw.team1.studyPlanner.enums.ModuleExamStatus;

import java.util.List;

public record ModuleAttemptsResponseDTO(Long enrollmentId,
                                        String moduleNumber,
                                        String moduleName,
                                        boolean gradable,
                                        Integer usedAttempts,
                                        Integer remainingAttempts,
                                        ModuleExamStatus moduleExamStatus,
                                        Boolean critical,
                                        List<ExamAttemptResponseDTO> examAttempts) {
}
