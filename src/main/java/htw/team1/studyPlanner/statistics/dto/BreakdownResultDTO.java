package htw.team1.studyPlanner.statistics.dto;

import java.util.LinkedHashMap;

// Ergebnis einer Aufschluesselung (z. B. bestanden / nicht bestanden) inklusive Gesamtsumme.
// Die Summe ist verdeckt, sobald das laut Anonymisierungskonzept noetig ist
// - niemals unabhaengig von diesem DTO neu berechnen.
public record BreakdownResultDTO(
        LinkedHashMap<String, StatisticResultDTO<Integer>> categories,
        StatisticResultDTO<Integer> total
) {
}