package htw.team1.studyPlanner.student.service;

import htw.team1.studyPlanner.enums.Cycle;
import htw.team1.studyPlanner.exception.ResourceNotFoundException;
import htw.team1.studyPlanner.semester.entity.Semester;
import htw.team1.studyPlanner.student.dto.SemesterOfStudyResponseDTO;
import htw.team1.studyPlanner.student.dto.StudentProfileResponseDTO;
import htw.team1.studyPlanner.student.entity.Student;
import htw.team1.studyPlanner.student.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Optional;

import static htw.team1.studyPlanner.semester.service.SemesterService.SUMMER_START_MONTH;
import static htw.team1.studyPlanner.semester.service.SemesterService.WINTER_START_MONTH;

// Alles rund um die Studentin selbst, z. B. ihr Fachsemester.
// Das Fachsemester wird nie gespeichert, sondern immer aus Startsemester und Datum berechnet.
@Service
public class StudentService
{

    // Regelstudienzeit in Semestern, fuer alle gleich (Vollzeit und Teilzeit).
    // Teilzeit ist nur eine Angabe fuer die Statistik.
    // TODO: spaeter aus der StuPO der Studentin lesen
    static final int STANDARD_PERIOD = 6;

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository)
    {
        this.studentRepository = studentRepository;
    }

    // ---------- Studierendenprofil laden ----------

    // Studierendenprofil des Kontos, falls es eins gibt (Lehrende und Admins haben keins).
    // Ohne Fehler, fuer Stellen, die auch ohne Profil weiterarbeiten (z. B. "Semester hinzufuegen").
    public Optional<Student> findByUserId(Long userId)
    {
        return studentRepository.findById(userId);
    }

    // Studierendenprofil des Kontos; ohne Profil 404 Not Found
    public Student getStudent(Long userId)
    {
        return findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Fuer dieses Konto gibt es kein Studierendenprofil."));
    }

    // ---------- Fachsemester der angemeldeten Studentin ----------

    // Fachsemester und Regelstudienzeit fuer das angemeldete Konto.
    // Konten ohne Studierendenprofil (z. B. Lehrende) haben kein Fachsemester -> 404.
    public SemesterOfStudyResponseDTO getSemesterOfStudy(Long userId)
    {
        Student student = getStudent(userId);
        return new SemesterOfStudyResponseDTO(semesterOfStudyToday(student), STANDARD_PERIOD);
    }

    // Profil- und Studiendaten des angemeldeten Kontos fuer die Seite "Mein Profil".
    // Konten ohne Studierendenprofil (z. B. Lehrende) -> 404.
    public StudentProfileResponseDTO getStudentProfile(Long userId)
    {
        Student student = getStudent(userId);
        return new StudentProfileResponseDTO(
                student.getStudentUser().getUsername(),
                student.getStudentUser().getEmailAddress(),
                student.getMatriculationSemester().getSemesterLabel(),
                semesterOfStudyToday(student),
                STANDARD_PERIOD,
                student.getStudyMode()
        );
    }

    // ---------- Startplaene ----------

    // Wie viele Semesterplaene beim Start angelegt werden: mindestens die Regelstudienzeit,
    // bei laengerem Studium bis zum aktuellen Semester (z. B. Fachsemester 8 -> 8 Plaene).
    public int numberOfStartPlans(Student student)
    {
        return Math.max(STANDARD_PERIOD, semesterOfStudyToday(student));
    }

    // Fachsemester der Studentin am heutigen Tag
    private static int semesterOfStudyToday(Student student)
    {
        Semester startSemester = student.getMatriculationSemester();
        return calculateSemesterOfStudy(startSemester.getCycle(), startSemester.getYear(), LocalDate.now());
    }

    // ---------- Fachsemester berechnen ----------

    // Fachsemester = aktuelles Semester - Startsemester + 1, mindestens 1
    // (wer sich vor Studienbeginn registriert, ist trotzdem im 1. Fachsemester).
    // Ohne Datenbank und ohne LocalDate.now(): Das Datum ist ein Parameter, damit Tests feste Daten nutzen koennen.
    // Package-private: intern und fuer Tests.
    static int calculateSemesterOfStudy(Cycle startCycle, int startYear, LocalDate date)
    {
        int currentSemester = semesterNumberOfDate(date);
        int startSemester = semesterNumber(startCycle, startYear);
        return Math.max(1, currentSemester - startSemester + 1);
    }

    // ---------- Intern ----------

    // Nummer des Semesters, in dem das Datum liegt. Gleiche Monatsregel wie
    // SemesterService.getOrCreateSemesterByDate, legt aber nichts in der Datenbank an:
    // April bis September = SoSe des Jahres, Oktober bis Dezember = WiSe des Jahres,
    // Januar bis Maerz = WiSe des Vorjahres (WiSe 2026/27 ist als WISE 2026 gespeichert).
    private static int semesterNumberOfDate(LocalDate date)
    {
        int month = date.getMonthValue();
        int year = date.getYear();

        boolean isSummer = month >= SUMMER_START_MONTH && month < WINTER_START_MONTH;
        if (isSummer)
        {
            return semesterNumber(Cycle.SOSE, year);
        }

        boolean winterStartedThisYear = month >= WINTER_START_MONTH;
        if (winterStartedThisYear)
        {
            return semesterNumber(Cycle.WISE, year);
        }
        return semesterNumber(Cycle.WISE, year - 1);
    }

    // Fortlaufende Nummer eines Semesters, damit man einfach subtrahieren kann:
    // SoSe 2026 = 4052, WiSe 2026/27 = 4053, SoSe 2027 = 4054
    private static int semesterNumber(Cycle cycle, int year)
    {
        int number = year * 2;
        if (cycle == Cycle.WISE)
        {
            number = number + 1;
        }
        return number;
    }
}
