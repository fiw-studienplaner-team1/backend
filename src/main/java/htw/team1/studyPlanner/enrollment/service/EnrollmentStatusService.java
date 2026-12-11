package htw.team1.studyPlanner.enrollment.service;

import htw.team1.studyPlanner.enrollment.entity.Enrollment;
import htw.team1.studyPlanner.enums.EnrollmentStatus;
import htw.team1.studyPlanner.examAttempt.entity.ExamAttempt;
import htw.team1.studyPlanner.examAttempt.repository.ExamAttemptRepository;
import htw.team1.studyPlanner.examAttempt.service.ExamAttemptService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class EnrollmentStatusService {
    //TODO: Durch die eingeloggte Studentin ersetzen, sobald der Login fertig ist
    private static final Long TEST_STUDENT_ID = 1L;

    private final ExamAttemptRepository examAttemptRepository;

    public EnrollmentStatusService(ExamAttemptRepository examAttemptRepository) {
        this.examAttemptRepository = examAttemptRepository;
    }

    // Status jeder Belegung der Studentin: BELEGT, BESTANDEN oder NICHT_BESTANDEN
    @Transactional(readOnly = true)
    public Map<Long, EnrollmentStatus> getStatusByEnrollmentId(List<Enrollment> enrollments) {
        List<ExamAttempt> attempts = examAttemptRepository
                .findByEnrollmentSemesterPlanUserIdOrderByEnrollmentIdAscAttemptNumberAsc(TEST_STUDENT_ID);

        Map<Long, List<ExamAttempt>> attemptsByEnrollmentId = attempts.stream()
                .collect(Collectors.groupingBy(a -> a.getEnrollment().getId()));

        return enrollments.stream()
                .collect(Collectors.toMap(
                        Enrollment::getId,
                        e -> statusOf(attemptsByEnrollmentId.getOrDefault(e.getId(), List.of()))));
    }

    private static EnrollmentStatus statusOf(List<ExamAttempt> attemptsOfEnrollment) {
        if (attemptsOfEnrollment.isEmpty()) return EnrollmentStatus.BELEGT;
        if (ExamAttemptService.containsPassedAttempt(attemptsOfEnrollment)) return EnrollmentStatus.BESTANDEN;
        return EnrollmentStatus.NICHT_BESTANDEN;
    }
}