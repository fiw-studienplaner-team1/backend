package htw.team1.studyPlanner.semester.service;

import htw.team1.studyPlanner.semester.entity.Semester;
import htw.team1.studyPlanner.enums.Cycle;
import htw.team1.studyPlanner.semester.repository.SemesterRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class SemesterService {

    // Logger fuer Meldungen in der Konsole
    private final Logger LOG = LoggerFactory.getLogger(getClass());

    private final SemesterRepository semesterRepository;

    public SemesterService(SemesterRepository semesterRepository) {
        this.semesterRepository = semesterRepository;
    }
    // Liefert das Semester; legt es an, falls es noch nicht existiert
    public Semester getOrCreate(Cycle cycle, Integer year) {
       // Programmierfehler, kein Nutzerfehler (der Turnus wird immer berechnet):
       // landet bewusst als 500 im Fallback-Handler des GlobalExceptionHandler
       if(cycle == Cycle.SONST){
           throw new IllegalArgumentException("Ein Semester muss WISE oder SOSE sein.");
       }
        return semesterRepository.findByCycleAndYear(cycle, year)
                .orElseGet(() -> createSemester(cycle, year));
    }

    // Baut ein neues Semester mit berechneten Daten und speichert es
    private Semester createSemester(Cycle cycle, Integer year) {
        LocalDate startDate;
        LocalDate endDate;

        if (cycle == Cycle.SOSE) {
            startDate = LocalDate.of(year, 4, 1);
            endDate = LocalDate.of(year, 9, 30);
        } else {
            startDate = LocalDate.of(year, 10, 1);
            endDate = LocalDate.of(year + 1, 3, 31);
        }

        Semester semester = new Semester(cycle, year, startDate, endDate);
        Semester saved = semesterRepository.save(semester);
        // Semester entstehen automatisch (ohne eigenen Endpunkt), deshalb hier loggen
        LOG.info("Semester {} {} angelegt ({} bis {})", cycle, year, startDate, endDate);
        return saved;
    }
}
