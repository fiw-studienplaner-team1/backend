package htw.team1.studyPlanner.student.service;

import htw.team1.studyPlanner.enums.Cycle;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

// Reiner Unit-Test ohne Spring und ohne Datenbank: calculateSemesterOfStudy ist eine statische Rechnung
class StudentServiceTest
{

    // ---------- Fachsemester ----------

    @Test
    void calculateSemesterOfStudy_WhenStartWinter2025AndNovember2026_ShouldReturn3()
    {
        // WiSe 2025/26 = 1, SoSe 2026 = 2, WiSe 2026/27 = 3
        int result = StudentService.calculateSemesterOfStudy(Cycle.WISE, 2025, LocalDate.of(2026, 11, 11));

        assertThat(result).isEqualTo(3);
    }

    @Test
    void calculateSemesterOfStudy_WhenStartSummer2026AndNovember2026_ShouldReturn2()
    {
        int result = StudentService.calculateSemesterOfStudy(Cycle.SOSE, 2026, LocalDate.of(2026, 11, 11));

        assertThat(result).isEqualTo(2);
    }

    @Test
    void calculateSemesterOfStudy_WhenFirstDayOfStartSemester_ShouldReturn1()
    {
        int result = StudentService.calculateSemesterOfStudy(Cycle.WISE, 2026, LocalDate.of(2026, 10, 1));

        assertThat(result).isEqualTo(1);
    }

    @Test
    void calculateSemesterOfStudy_WhenBeforeStartSemester_ShouldReturn1()
    {
        // Registriert vor Studienbeginn: rechnerisch 0, aber mindestens 1
        int result = StudentService.calculateSemesterOfStudy(Cycle.WISE, 2026, LocalDate.of(2026, 9, 10));

        assertThat(result).isEqualTo(1);
    }

    @Test
    void calculateSemesterOfStudy_WhenMarch31_ShouldStillCountAsWinterOfPreviousYear()
    {
        // 31.03.2027 gehoert noch zum WiSe 2026/27
        int result = StudentService.calculateSemesterOfStudy(Cycle.WISE, 2026, LocalDate.of(2027, 3, 31));

        assertThat(result).isEqualTo(1);
    }

    @Test
    void calculateSemesterOfStudy_WhenApril1_ShouldCountAsSummerOfSameYear()
    {
        // 01.04.2027 ist der erste Tag des SoSe 2027
        int result = StudentService.calculateSemesterOfStudy(Cycle.WISE, 2026, LocalDate.of(2027, 4, 1));

        assertThat(result).isEqualTo(2);
    }
}
