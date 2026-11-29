package htw.team1.studyPlanner.semester.repository;

import htw.team1.studyPlanner.semester.entity.Semester;
import htw.team1.studyPlanner.enums.Cycle;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface SemesterRepository extends JpaRepository<Semester, Long> {
    // Alle Semester in zeitlicher Reihenfolge (genutzt von SemesterService.findAll, z. B. fuer die Startvorbereitung)
    List<Semester> findAllByOrderByStartDateAsc();

    Optional<Semester> findByCycleAndYear(Cycle cycle, Integer year);

    // Alle Semester, die zwischen zwei Daten beginnen (beide inklusive), in zeitlicher Reihenfolge
    List<Semester> findByStartDateBetweenOrderByStartDateAsc(LocalDate from, LocalDate to);
}
