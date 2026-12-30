package htw.team1.studyPlanner.statistics.service;

import htw.team1.studyPlanner.enums.SuppressionReason;
import htw.team1.studyPlanner.statistics.dto.BreakdownResultDTO;
import htw.team1.studyPlanner.statistics.dto.StatisticResultDTO;
import htw.team1.studyPlanner.statistics.entity.AnonymizationConfig;
import htw.team1.studyPlanner.statistics.repository.AnonymizationConfigRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Service
public class AnonymizationService {

    private static final Logger LOG = LoggerFactory.getLogger(AnonymizationService.class);

    private static final long CONFIG_ID = 1L;

    private final AnonymizationConfigRepository configRepository;

    public AnonymizationService(AnonymizationConfigRepository configRepository) {
        this.configRepository = configRepository;
    }

    // Loggt eine Warnung und nutzt den sicheren Mindestwert, falls die Konfiguration
    // fehlt oder ungueltig ist (< MIN_ALLOWED_GROUP_SIZE).
    // So bleibt die Statistik-Funktion insgesamt verfuegbar, auch wenn z. B. jemand den
    // Wert per manuellem SQL-Update kaputt gesetzt hat. Ein gueltig konfigurierter Wert
    // (>= MIN_ALLOWED_GROUP_SIZE) wird dagegen unveraendert durchgereicht.
    public int getMinGroupSize() {
        return configRepository.findById(CONFIG_ID)
                .map(AnonymizationConfig::getMinGroupSize)
                .filter(value -> value >= AnonymizationConfig.MIN_ALLOWED_GROUP_SIZE)
                .orElseGet(() -> {
                    LOG.warn("AnonymizationConfig mit id {} fehlt oder enthaelt einen Wert unter {}. "
                                    + "Falle zurueck auf den Standardwert {}.",
                            CONFIG_ID, AnonymizationConfig.MIN_ALLOWED_GROUP_SIZE,
                            AnonymizationConfig.MIN_ALLOWED_GROUP_SIZE);
                    return AnonymizationConfig.MIN_ALLOWED_GROUP_SIZE;
                });
    }

    // Prueft einen einzelnen Wert gegen k. Eine Gruppengroesse von genau 0 ist
    // immer sichtbar.
    public <T> StatisticResultDTO<T> evaluateKAnonymity(T value, int groupSize) {
        int minGroupSize = getMinGroupSize();
        if (isTooSmall(groupSize, minGroupSize)) {
            return StatisticResultDTO.suppressed(SuppressionReason.GROUP_TOO_SMALL);
        }
        return StatisticResultDTO.visible(value);
    }

    // Liefert jetzt ein BreakdownResultDTO statt einer rohen Map, damit die
    // Gesamtsumme nicht mehr am Service vorbei unabhaengig berechnet werden kann
    public BreakdownResultDTO evaluateBreakdownKAnonymity(LinkedHashMap<String, Integer> categoryCounts) {
        int minGroupSize = getMinGroupSize();

        Set<String> toSuppress = new HashSet<>();
        int total = 0;
        for (Map.Entry<String, Integer> entry : categoryCounts.entrySet()) {
            total += entry.getValue();
            if (isTooSmall(entry.getValue(), minGroupSize)) {
                toSuppress.add(entry.getKey());
            }
        }

        // Komplementaere Sperrung nur noetig/moeglich, wenn es ueberhaupt eine zweite
        // Kategorie gibt.
        if (toSuppress.size() == 1 && categoryCounts.size() > 1) {
            String alreadySuppressed = toSuppress.iterator().next();
            pickAdditionalCategoryToSuppress(categoryCounts, alreadySuppressed)
                    .ifPresent(toSuppress::add);
        }

        LinkedHashMap<String, StatisticResultDTO<Integer>> categories = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> entry : categoryCounts.entrySet()) {
            categories.put(entry.getKey(), toResult(entry.getValue(), toSuppress.contains(entry.getKey())));
        }

        boolean totalSuppressed = isTotalSuppressed(total, minGroupSize, toSuppress.size(), categoryCounts.size());
        return new BreakdownResultDTO(categories, toResult(total, totalSuppressed));
    }

    // Eine Gruppengroesse von genau 0 gilt nie als "zu klein"
    private boolean isTooSmall(int groupSize, int minGroupSize) {
        return groupSize > 0 && groupSize < minGroupSize;
    }

    // Entscheidet, ob die Gesamtsumme zusaetzlich zur eigenen Schwellenwert-Pruefung
    // verdeckt werden muss: verdeckt, sobald mindestens eine, aber nicht alle Kategorien verdeckt sind.
    // Sonderfall: bei genau einer Kategorie ist "alle verdeckt" gleichbedeutend mit "Summe == versteckter
    // Wert" - deshalb bleibt die Summe in diesem einen Fall trotzdem verdeckt.
    private boolean isTotalSuppressed(int total, int minGroupSize, int suppressedCount, int categoryCount) {
        if (isTooSmall(total, minGroupSize)) {
            return true;
        }
        if (suppressedCount == 0) {
            return false;
        }
        boolean allSuppressed = suppressedCount == categoryCount;
        return !(allSuppressed && categoryCount >= 2);
    }

    private StatisticResultDTO<Integer> toResult(int count, boolean suppressed) {
        return suppressed
                ? StatisticResultDTO.suppressed(SuppressionReason.GROUP_TOO_SMALL)
                : StatisticResultDTO.visible(count);
    }

    // Waehlt die zusaetzlich zu verdeckende Kategorie aus. Kategorien mit Anzahl == 0
    // sind nie Kandidaten, die hierfür herangezogen werden koennen.
    private Optional<String> pickAdditionalCategoryToSuppress(
            LinkedHashMap<String, Integer> categoryCounts, String alreadySuppressed) {
        List<String> orderedKeys = new ArrayList<>(categoryCounts.keySet());
        int suppressedIndex = orderedKeys.indexOf(alreadySuppressed);

        String bestCandidate = null;
        int bestCount = Integer.MAX_VALUE;
        int bestDistance = Integer.MAX_VALUE;

        for (int i = 0; i < orderedKeys.size(); i++) {
            String key = orderedKeys.get(i);
            int count = categoryCounts.get(key);
            if (i == suppressedIndex || count == 0) {
                continue;
            }
            int distance = Math.abs(i - suppressedIndex);
            if (count < bestCount || (count == bestCount && distance < bestDistance)) {
                bestCandidate = key;
                bestCount = count;
                bestDistance = distance;
            }
        }
        return Optional.ofNullable(bestCandidate);
    }
}