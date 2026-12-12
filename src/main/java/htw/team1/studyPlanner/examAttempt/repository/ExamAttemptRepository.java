package htw.team1.studyPlanner.examAttempt.repository;

import htw.team1.studyPlanner.enums.ExamStatus;
import htw.team1.studyPlanner.examAttempt.entity.ExamAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ExamAttemptRepository extends JpaRepository<ExamAttempt, Long> {

    List<ExamAttempt> findByEnrollmentSemesterPlanUserIdOrderByEnrollmentIdAscAttemptNumberAsc(Long userId);

    @Query("SELECT ea FROM ExamAttempt ea " +
            "WHERE ea.enrollment.semesterPlan.user.id = :userId " +
            "AND ea.enrollment.moduleOffering.module.id = :moduleId " +
            "ORDER BY ea.enrollment.semesterPlan.semester.startDate ASC, ea.id ASC")
    List<ExamAttempt> findAllByUserIdAndModuleIdOrderBySemesterStartDateAsc(
            @Param("userId") Long userId,
            @Param("moduleId") Long moduleId);
    boolean existsByEnrollmentId(Long enrollmentId);

    List<ExamAttempt> findByEnrollmentSemesterPlanIdIn(List<Long> semesterPlanIds);

}
