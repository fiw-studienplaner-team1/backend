package htw.team1.studyPlanner.semester.repository;

import htw.team1.studyPlanner.enums.Cycle;
import htw.team1.studyPlanner.semester.entity.Semester;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface SemesterRepository extends JpaRepository<Semester, Long>
{
    // Alle Semester in zeitlicher Reihenfolge (genutzt von SemesterService.findAll, z. B. fuer die Startvorbereitung)
    List<Semester> findAllSemestersByOrderByStartDateAsc();

    Optional<Semester> findSemesterByCycleAndYear(Cycle cycle, Integer year);

    // Holt alle Semester vom ersten bis zum letzten Plan, damit im GET /semesterplans auch Semester
    // ohne Plan dazwischen erscheinen (z. B. Plaene fuer WiSe 26/27 und WiSe 27/28 -> SoSe 2027 als "Luecke").
    // TODO: Eventuell entfernen, das Frontend erzeugt aktuell keine Luecken. Dann auch entfernen:
    // SemesterService.findSemestersFromTo, toGapResponse und Schritte 4-5 in SemesterPlanService.getSemesterPlans,
    // die Luecken-Tests in SemesterPlanControllerTest.
    List<Semester> findByStartDateBetweenOrderByStartDateAsc(LocalDate from, LocalDate to);
}
