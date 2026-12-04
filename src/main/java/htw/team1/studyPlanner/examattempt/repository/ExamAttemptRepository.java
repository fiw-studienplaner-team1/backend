package htw.team1.studyPlanner.examattempt.repository;

import htw.team1.studyPlanner.enums.ExamStatus;
import htw.team1.studyPlanner.examattempt.entity.ExamAttempt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ExamAttemptRepository extends JpaRepository<ExamAttempt, Long> {

    List<ExamAttempt> findByEnrollmentSemesterPlanUserIdOrderByEnrollmentIdAscAttemptNumberAsc(Long userId);
    List<ExamAttempt> findByEnrollmentIdOrderByAttemptNumberAsc(Long enrollmentId);

    //Prüft vor dem Anlegen eines neuen Versuchs,
    // ob diese Versuchsnummer für diese Belegung schon existiert
    boolean existsByEnrollmentIdAndAttemptNumber(Long enrollmentId, Integer attemptNumber);

    //Prüft z. B., ob eine Belegung schon einen Versuch mit einem bestimmten ExamStatus hat
    boolean existsByEnrollmentIdAndStatus(Long enrollmentId, ExamStatus status);

    long countByEnrollmentIdAndStatus(Long enrollmentId, ExamStatus status);


    Optional<ExamAttempt> findByIdAndEnrollmentId(Long id, Long enrollmentId);
}
