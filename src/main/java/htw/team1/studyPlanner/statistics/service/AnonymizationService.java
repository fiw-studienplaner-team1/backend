package htw.team1.studyPlanner.statistics.service;

import htw.team1.studyPlanner.enums.SuppressionReason;
import htw.team1.studyPlanner.statistics.entity.AnonymizationConfig;
import htw.team1.studyPlanner.statistics.dto.StatisticResultDTO;
import htw.team1.studyPlanner.statistics.repository.AnonymizationConfigRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// NEU
@Service
public class AnonymizationService {

    private static final long CONFIG_ID = 1L;
    private static final int DEFAULT_MIN_GROUP_SIZE = 3;

    private final AnonymizationConfigRepository configRepository;

    public AnonymizationService(AnonymizationConfigRepository configRepository) {
        this.configRepository = configRepository;
    }

    // Liest Schwellwert k aus der Datenbank, falls es sie nicht gibt ist default 3
    public int getMinGroupSize() {
        return configRepository.findById(CONFIG_ID)
                .map(AnonymizationConfig::getMinGroupSize)
                .orElse(DEFAULT_MIN_GROUP_SIZE);
    }

    // Pruefung ob Wert anonymisiert werden muss oder nicht
    public <T> StatisticResultDTO<T> evaluateKAnonymity(T value, int groupSize) {
        if (groupSize > 0 && groupSize < getMinGroupSize()) {
            return StatisticResultDTO.suppressed(SuppressionReason.GROUP_TOO_SMALL);
        }
        return StatisticResultDTO.visible(value);
    }

    // Pruefung ob komplementaere Sperrung erforderlich ist (siehe Wiki Anonymisierungskonzept)
    public LinkedHashMap<String, StatisticResultDTO<Integer>> evaluateBreakdownKAnonymity(
            LinkedHashMap<String, Integer> categoryCounts
    ) {
        int minGroupSize = getMinGroupSize();

        // Bei hoechstens einer Kategorie ist komplementaere Sperrung nicht moeglich/noetig -
        // es gibt keine zweite Kategorie, gegen die man zurueckrechnen koennte.
        if (categoryCounts.size() <= 1) {
            LinkedHashMap<String, StatisticResultDTO<Integer>> singleResult = new LinkedHashMap<>();
            for (Map.Entry<String, Integer> entry : categoryCounts.entrySet()) {
                int count = entry.getValue();
                if (count > 0 && count < minGroupSize) {
                    singleResult.put(entry.getKey(), StatisticResultDTO.suppressed(SuppressionReason.GROUP_TOO_SMALL));
                } else {
                    singleResult.put(entry.getKey(), StatisticResultDTO.visible(count));
                }
            }
            return singleResult;
        }

        LinkedHashMap<String, Boolean> toSuppress = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> entry : categoryCounts.entrySet()) {
            int count = entry.getValue();
            toSuppress.put(entry.getKey(), count > 0 && count < minGroupSize);
        }

        long suppressedCount = toSuppress.values().stream().filter(Boolean::booleanValue).count();

        if (suppressedCount == 1) {
            String additional = pickAdditionalCategoryToSuppress(categoryCounts, toSuppress);
            toSuppress.put(additional, true);
        }

        LinkedHashMap<String, StatisticResultDTO<Integer>> result = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> entry : categoryCounts.entrySet()) {
            String category = entry.getKey();
            if (toSuppress.get(category)) {
                result.put(category, StatisticResultDTO.suppressed(SuppressionReason.GROUP_TOO_SMALL));
            } else {
                result.put(category, StatisticResultDTO.visible(entry.getValue()));
            }
        }
        return result;
    }

    private String pickAdditionalCategoryToSuppress(
            LinkedHashMap<String, Integer> categoryCounts,
            LinkedHashMap<String, Boolean> toSuppress
    ) {
        String alreadySuppressed = toSuppress.entrySet().stream()
                .filter(Map.Entry::getValue)
                .map(Map.Entry::getKey)
                .findFirst()
                .orElseThrow();

        List<String> orderedKeys = new ArrayList<>(categoryCounts.keySet());
        int suppressedIndex = orderedKeys.indexOf(alreadySuppressed);

        String bestCandidate = null;
        int bestCount = Integer.MAX_VALUE;
        int bestDistance = Integer.MAX_VALUE;

        // Geht alle noch sichtbaren Kategorien durch und merkt sich die "beste" als Kandidat für die Zusatz-Sperrung
        for (int i = 0; i < orderedKeys.size(); i++) {
            String key = orderedKeys.get(i);
            if (toSuppress.get(key)) {
                continue;
            }
            int count = categoryCounts.get(key);
            int distance = Math.abs(i - suppressedIndex);

            if (count < bestCount || (count == bestCount && distance < bestDistance)) {
                bestCandidate = key;
                bestCount = count;
                bestDistance = distance;
            }
        }
        return bestCandidate;
    }
}