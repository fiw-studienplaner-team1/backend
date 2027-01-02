package htw.team1.studyPlanner.statistics.service;

import htw.team1.studyPlanner.enums.ExamStatus;
import htw.team1.studyPlanner.enums.Grade;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;

// Gemeinsame Berechnungen fuer alle Statistiken. Rechnet nur, laedt keine Daten und anonymisiert nicht.
//
// WICHTIG:
// - Jeder Eintrag in einer Liste steht fuer genau eine Person.Das muss die aufrufende Klasse sicherstellen,
// der Service kann mehrere Versuche derselben Person nicht erkennen.
// - Die Ergebnisse sind Rohwerte und muessen vor der Ausgabe durch den AnonymizationService.
// - Gerundet wird erst im Frontend.
@Service
public class StatisticsCalculationService {

    private static final BigDecimal LOWER_QUARTILE = new BigDecimal("0.25");
    private static final BigDecimal MEDIAN = new BigDecimal("0.5");
    private static final BigDecimal UPPER_QUARTILE = new BigDecimal("0.75");

    // Genauigkeit beim Teilen (16 Stellen), weil z. B. 6/7 unendlich viele Nachkommastellen hat
    private static final MathContext PRECISION = MathContext.DECIMAL64;

    // Anzahl der Personen, 0 bei leerer Gruppe
    public int count(List<?> valuesPerStudent) {
        requireValid(valuesPerStudent);
        return valuesPerStudent.size();
    }

    // Anteil zwischen 0 und 1 (0.75 entspricht 75 %).
    // - 0 von 5: Alle 5 haben nicht bestanden, die Quote ist 0 (echter Wert).
    // - 0 von 0: Niemand hat teilgenommen, es gibt keine Quote (Optional ist leer).
    public Optional<BigDecimal> rate(int part, int total) {
        if (part < 0 || part > total) {
            throw new IllegalArgumentException("Ungueltige Quote: " + part + " von " + total);
        }
        if (total == 0) {
            return Optional.empty();
        }
        return Optional.of(BigDecimal.valueOf(part).divide(BigDecimal.valueOf(total), PRECISION));
    }

    public Optional<BigDecimal> lowerQuartile(List<BigDecimal> valuesPerStudent) {
        return quantile(valuesPerStudent, LOWER_QUARTILE);
    }

    public Optional<BigDecimal> median(List<BigDecimal> valuesPerStudent) {
        return quantile(valuesPerStudent, MEDIAN);
    }

    public Optional<BigDecimal> upperQuartile(List<BigDecimal> valuesPerStudent) {
        return quantile(valuesPerStudent, UPPER_QUARTILE);
    }

    public Optional<BigDecimal> average(List<BigDecimal> valuesPerStudent) {
        requireValid(valuesPerStudent);
        if (valuesPerStudent.isEmpty()) {
            return Optional.empty();
        }
        BigDecimal sum = valuesPerStudent.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return Optional.of(sum.divide(BigDecimal.valueOf(valuesPerStudent.size()), PRECISION));
    }

    // Die beste Note ist die kleinste Zahl
    public Optional<BigDecimal> bestGrade(List<BigDecimal> gradesPerStudent) {
        requireValid(gradesPerStudent);
        return gradesPerStudent.stream().min(BigDecimal::compareTo);
    }

    public Optional<BigDecimal> worstGrade(List<BigDecimal> gradesPerStudent) {
        requireValid(gradesPerStudent);
        return gradesPerStudent.stream().max(BigDecimal::compareTo);
    }

    // Anzahl je Notenstufe ("1.0" bis "5.0") in der Reihenfolge von Grade, auch Stufen mit 0.
    // Liefert die echten Anzahlen. Was davon angezeigt werden darf, entscheidet der AnonymizationService.
    public LinkedHashMap<String, Integer> gradeDistribution(List<BigDecimal> gradesPerStudent) {
        requireValid(gradesPerStudent);
        LinkedHashMap<String, Integer> distribution = new LinkedHashMap<>();
        for (Grade grade : Grade.values()) {
            distribution.put(toKey(grade), 0);
        }
        for (BigDecimal value : gradesPerStudent) {
            distribution.merge(toKey(findGrade(value)), 1, Integer::sum);
        }
        return distribution;
    }

    // Anzahl bestanden / nicht bestanden in der Reihenfolge von ExamStatus.
    // Funktioniert auch fuer unbenotete Module.
    public LinkedHashMap<String, Integer> passFailDistribution(List<ExamStatus> statusPerStudent) {
        requireValid(statusPerStudent);
        LinkedHashMap<String, Integer> distribution = new LinkedHashMap<>();
        for (ExamStatus status : ExamStatus.values()) {
            distribution.put(status.name(), Collections.frequency(statusPerStudent, status));
        }
        return distribution;
    }

    // Lineare Interpolation wie QUARTILE.INKL in Excel: Liegt die Position zwischen zwei Werten,
    // wird anteilig zwischen ihnen gerechnet.
    private Optional<BigDecimal> quantile(List<BigDecimal> values, BigDecimal share) {
        requireValid(values);
        if (values.isEmpty()) {
            return Optional.empty();
        }
        List<BigDecimal> sorted = values.stream().sorted().toList();
        BigDecimal position = share.multiply(BigDecimal.valueOf(sorted.size() - 1));
        int lowerIndex = position.intValue();
        BigDecimal lowerValue = sorted.get(lowerIndex);
        if (lowerIndex == sorted.size() - 1) {
            return Optional.of(lowerValue); // nur bei einem einzigen Wert
        }
        BigDecimal upperValue = sorted.get(lowerIndex + 1);
        BigDecimal fraction = position.subtract(BigDecimal.valueOf(lowerIndex));
        return Optional.of(lowerValue.add(upperValue.subtract(lowerValue).multiply(fraction)));
    }

    private Grade findGrade(BigDecimal value) {
        return Arrays.stream(Grade.values())
                .filter(grade -> grade.getValue().compareTo(value) == 0)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Ungueltige Note in der Statistik: " + value));
    }

    private String toKey(Grade grade) {
        return grade.getValue().toPlainString();
    }

    // Bricht mit einem Fehler ab, wenn die Liste fehlt oder fuer eine Person kein Wert eingetragen ist (null).
    // Ueberspringen waere falsch: Bei 1.0 / null / 3.0 kaeme der Durchschnitt 2.0 aus nur 2 statt 3 Personen
    // heraus, ohne dass es jemand merkt.
    // Kein Fehler: eine leere Liste oder eine Note, die niemand erreicht hat (sie kommt in der Liste nicht vor).
    private void requireValid(List<?> values) {
        if (values == null || values.stream().anyMatch(value -> value == null)) {
            throw new IllegalArgumentException("Liste oder einzelner Wert fuer die Statistik fehlt.");
        }
    }
}