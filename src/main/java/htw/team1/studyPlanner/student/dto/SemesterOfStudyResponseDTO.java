package htw.team1.studyPlanner.student.dto;

// Fachsemester der angemeldeten Studentin und die Regelstudienzeit.
// semesterOfStudy kann groesser als standardPeriod sein (z. B. 8 von 6), es wird nicht begrenzt.
public record SemesterOfStudyResponseDTO(int semesterOfStudy, int standardPeriod)
{
}
