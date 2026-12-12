package htw.team1.studyPlanner.semesterplan.repository;

import htw.team1.studyPlanner.semesterplan.entity.SemesterPlan;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SemesterPlanRepository extends JpaRepository<SemesterPlan, Long>
{
    // Gibt es fuer diese Studentin in diesem Semester schon einen Plan?
    boolean existsByUserIdAndSemesterId(Long userId, Long semesterId);

    // Alle Plaene einer Studentin, sortiert nach Semesterbeginn (Semester gleich mitladen)
    @EntityGraph(attributePaths = "semester")
    List<SemesterPlan> findByUserIdOrderBySemesterStartDateAsc(Long userId);

    // Plan mit dieser Id, aber nur wenn er der Studentin gehoert (sonst leer -> 404 im Service)
    Optional<SemesterPlan> findByIdAndUserId(Long id, Long userId);

    // Der zeitlich letzte Plan einer Studentin (fuer "Semester hinzufuegen": das Semester danach)
    @EntityGraph(attributePaths = "semester")
    Optional<SemesterPlan> findFirstByUserIdOrderBySemesterStartDateDesc(Long userId);

    // Alle ungesperrten Plaene einer Studentin (fuer "Plan leeren": gesperrte Plaene werden uebersprungen)
    List<SemesterPlan> findByUserIdAndLockedFalse(Long userId);

    List<SemesterPlan> userId(Long userId);
}
