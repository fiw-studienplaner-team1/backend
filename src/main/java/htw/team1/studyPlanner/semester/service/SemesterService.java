package htw.team1.studyPlanner.semester.service;

import htw.team1.studyPlanner.enums.Cycle;
import htw.team1.studyPlanner.semester.entity.Semester;
import htw.team1.studyPlanner.semester.repository.SemesterRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Alles rund um Semester (Hochschulsemester wie "WiSe 2026/27", nicht das Fachsemester einer Userin):
// berechnen, welches Semester zu einem Datum gehoert, und fehlende Semester automatisch anlegen.
// Semester haben keinen eigenen Endpunkt, sie entstehen nur ueber diesen Service.
@Service
public class SemesterService
{

    // Semestergrenzen, die EINZIGE Stelle dafuer: SoSe beginnt am 1. April, WiSe am 1. Oktober.
    // Das Ende eines Semesters ist immer der Tag vor dem Beginn des naechsten (30.09. bzw. 31.03.).
    // Public, damit z. B. StudentService (Fachsemester) dieselben Grenzen nutzt statt eigene Zahlen.
    public static final int SUMMER_START_MONTH = 4;
    public static final int WINTER_START_MONTH = 10;

    // Logger fuer Meldungen in der Konsole
    private final Logger LOG = LoggerFactory.getLogger(getClass());

    private final SemesterRepository semesterRepository;

    public SemesterService(SemesterRepository semesterRepository)
    {
        this.semesterRepository = semesterRepository;
    }

    // ---------- Ein bestimmtes Semester ----------

    // Liefert das Semester (z. B. WISE 2026); legt es an, falls es noch nicht existiert
    public Semester getOrCreate(Cycle cycle, Integer year)
    {
        // Programmierfehler, kein Nutzerfehler (der Turnus wird immer berechnet):
        // landet bewusst als 500 im Fallback-Handler des GlobalExceptionHandler
        if (cycle == Cycle.SONST)
        {
            throw new IllegalArgumentException("Ein Semester muss WISE oder SOSE sein.");
        }
        return semesterRepository.findSemesterByCycleAndYear(cycle, year)
                .orElseGet(() -> createSemester(cycle, year));
    }

    // ---------- Semester nach Datum ----------

    // Aktuelles Semester nach Kalender (fuer alle Userinnen gleich), NICHT das Fachsemester der Userin.
    // Plaene von Studentinnen beginnen am Startsemester (SemesterPlanService.createStartPlans).
    public Semester getOrCreateCurrentSemester()
    {
        return getOrCreateSemesterByDate(LocalDate.now());
    }

    // Semester, in dem das Datum liegt: Fundament für alles, was mit „aktuell“ oder „ab heute“ zu tun hat.
    // Mit Datum als Parameter, damit Tests ein festes Datum statt "heute" verwenden koennen.
    // Package-private: intern und fuer Tests; von aussen getOrCreateCurrentSemester() nutzen.

    Semester getOrCreateSemesterByDate(LocalDate date)
    {
        int month = date.getMonthValue();
        int year = date.getYear();

        boolean isSummer = month >= SUMMER_START_MONTH && month < WINTER_START_MONTH;
        if (isSummer)
        {
            return getOrCreate(Cycle.SOSE, year);
        }

        boolean winterStartedThisYear = month >= WINTER_START_MONTH;
        if (winterStartedThisYear)
        {
            return getOrCreate(Cycle.WISE, year);
        }
        return getOrCreate(Cycle.WISE, year - 1);
    }

    // ---------- Folgende Semester ----------

    // Das Semester direkt danach: SoSe 2027 -> WiSe 2027/28, WiSe 2027/28 -> SoSe 2028
    public Semester getOrCreateFollowingSemester(Semester semester)
    {
        if (semester.getCycle() == Cycle.SOSE)
        {
            return getOrCreate(Cycle.WISE, semester.getYear());
        }
        return getOrCreate(Cycle.SOSE, semester.getYear() + 1);
    }

    // Das aktuelle Semester und die folgenden, insgesamt count Semester (z. B. fuer die Startvorbereitung)
    public List<Semester> getOrCreateUpcomingSemestersFromNow(int count)
    {
        return getOrCreateUpcoming(LocalDate.now(), count);
    }

    // Das Semester zum Datum und die folgenden, insgesamt count Semester, in zeitlicher Reihenfolge.
    // Mit Datum als Parameter, damit Tests ein festes Datum statt "heute" verwenden koennen.
    // Package-private: intern und fuer Tests; von aussen getOrCreateUpcomingFromNow() nutzen.

    List<Semester> getOrCreateUpcoming(LocalDate from, int count)
    {
        List<Semester> semesters = new ArrayList<>();
        if (count <= 0)
        {
            return semesters;
        }

        Semester semester = getOrCreateSemesterByDate(from);
        semesters.add(semester);
        while (semesters.size() < count)
        {
            semester = getOrCreateFollowingSemester(semester);
            semesters.add(semester);
        }
        return semesters;
    }

    // ---------- Alle Semester ----------

    // Alle Semester, sortiert nach Beginn (auch vergangene, z. B. aus data.sql)
    public List<Semester> findAll()
    {
        return semesterRepository.findAllSemestersByOrderByStartDateAsc();
    }

    // Alle vorhandenen Semester von "from" bis "to" (beide inklusive), in zeitlicher Reihenfolge.
    // Legt nichts an, liest nur (z. B. fuer die Luecken im GET /semesterplans).
    // "from" darf nicht nach "to" liegen: Die DB wuerde sonst still eine leere Liste liefern.
    // Das waere ein Programmierfehler -> IllegalArgumentException (500 mit Log im GlobalExceptionHandler).
    public List<Semester> findSemestersFromTo(Semester from, Semester to)
    {
        if (from.getStartDate().isAfter(to.getStartDate()))
        {
            throw new IllegalArgumentException(
                    "findSemestersFromTo: " + from.getSemesterLabel() + " liegt nach " + to.getSemesterLabel());
        }
        return semesterRepository.findByStartDateBetweenOrderByStartDateAsc(from.getStartDate(), to.getStartDate());
    }

    // ---------- Intern: Semester anlegen ----------

    // Baut ein neues Semester mit Beginn und Ende (aus den Semestergrenzen oben) und speichert es
    private Semester createSemester(Cycle cycle, Integer year)
    {
        LocalDate startDate;
        LocalDate endDate;

        if (cycle == Cycle.SOSE)
        {
            startDate = LocalDate.of(year, SUMMER_START_MONTH, 1);                 // 01.04.
            endDate = LocalDate.of(year, WINTER_START_MONTH, 1).minusDays(1);      // 30.09.
        } else
        {
            startDate = LocalDate.of(year, WINTER_START_MONTH, 1);                 // 01.10.
            endDate = LocalDate.of(year + 1, SUMMER_START_MONTH, 1).minusDays(1);  // 31.03. des Folgejahres
        }

        Semester semester = new Semester(cycle, year, startDate, endDate);
        try
        {
            Semester saved = semesterRepository.save(semester);
            // Semester entstehen automatisch (ohne eigenen Endpunkt), deshalb hier loggen
            LOG.info("Semester {} {} angelegt ({} bis {})", cycle, year, startDate, endDate);
            return saved;
        } catch (DataIntegrityViolationException e)
        {
            // Gleichzeitiges Anlegen: Jemand anderes hat dasselbe Semester gerade angelegt, der
            // Unique-Constraint (cycle, year) hat unseres abgelehnt. Dann das vorhandene laden statt Fehler.
            return semesterRepository.findSemesterByCycleAndYear(cycle, year).orElseThrow(() -> e);
        }
    }
}
