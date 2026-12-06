package htw.team1.studyPlanner.examAttempt.repository;

import htw.team1.studyPlanner.enums.ExamStatus;
import htw.team1.studyPlanner.examAttempt.entity.ExamAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ExamAttemptRepository extends JpaRepository<ExamAttempt, Long> {

    List<ExamAttempt> findByEnrollmentSemesterPlanUserIdOrderByEnrollmentIdAscAttemptNumberAsc(Long userId);
    List<ExamAttempt> findByEnrollmentIdOrderByAttemptNumberAsc(Long enrollmentId);
    @Query("SELECT ea FROM ExamAttempt ea " +
            "WHERE ea.enrollment.semesterPlan.userId = :userId " +
            "AND ea.enrollment.moduleOffering.module.id = :moduleId " +
            "ORDER BY ea.attemptNumber ASC")
    List<ExamAttempt> findAllByUserIdAndModuleIdOrderByAttemptNumberAsc(
            @Param("userId") Long userId,
            @Param("moduleId") Long moduleId);
    boolean existsByEnrollmentId(Long enrollmentId);

    //Prüft vor dem Anlegen eines neuen Versuchs,
    // ob diese Versuchsnummer für diese Belegung schon existiert
    boolean existsByEnrollmentIdAndAttemptNumber(Long enrollmentId, Integer attemptNumber);

    //Prüft z. B., ob eine Belegung schon einen Versuch mit einem bestimmten ExamStatus hat
    boolean existsByEnrollmentIdAndStatus(Long enrollmentId, ExamStatus status);

    long countByEnrollmentIdAndStatus(Long enrollmentId, ExamStatus status);


    Optional<ExamAttempt> findByIdAndEnrollmentId(Long id, Long enrollmentId);
}
