package htw.team1.studyPlanner.statistics.service;

import htw.team1.studyPlanner.enums.SuppressionReason;
import htw.team1.studyPlanner.statistics.dto.BreakdownResultDTO;
import htw.team1.studyPlanner.statistics.dto.StatisticResultDTO;
import htw.team1.studyPlanner.statistics.entity.AnonymizationConfig;
import htw.team1.studyPlanner.statistics.repository.AnonymizationConfigRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class AnonymizationServiceTest {

    private static final long CONFIG_ID = 1L;

    @Autowired
    private AnonymizationService anonymizationService;

    @Autowired
    private AnonymizationConfigRepository configRepository;

    @BeforeEach
    void clearConfig() {
        configRepository.deleteAll();
    }

    @AfterEach
    void cleanUp() {
        configRepository.deleteAll();
    }

    // ---------- getMinGroupSize ----------

    @Test
    void getMinGroupSize_WhenConfigured_ShouldReturnConfiguredValue() {
        saveConfig(5);

        assertThat(anonymizationService.getMinGroupSize()).isEqualTo(5);
    }

    @Test
    void getMinGroupSize_WhenStoredValueEqualsAllowedMinimum_ShouldReturnStoredValue() {
        saveConfig(3);

        assertThat(anonymizationService.getMinGroupSize()).isEqualTo(3);
    }

    @Test
    void getMinGroupSize_WhenConfigMissing_ShouldFallBackToDefault() {
        assertThat(anonymizationService.getMinGroupSize()).isEqualTo(3);
    }

    @Test
    void getMinGroupSize_WhenStoredValueBelowAllowedMinimum_ShouldFallBackToDefault() {
        // 2 ist der groesste ungueltige Wert. Ueber das echte Repository laesst er sich wegen @Min
        // nicht speichern, deshalb wird der kaputte Datensatz hier per Mock simuliert.
        AnonymizationService serviceWithBrokenConfig = serviceWithStoredMinGroupSize(2);

        assertThat(serviceWithBrokenConfig.getMinGroupSize()).isEqualTo(3);
    }

    // ---------- getConfig / setMinGroupSize ----------

    @Test
    void getConfig_WhenConfigExists_ShouldReturnStoredConfig() {
        saveConfig(5);

        AnonymizationConfig config = anonymizationService.getConfig();

        assertThat(config.getMinGroupSize()).isEqualTo(5);
        assertThat(config.getUpdatedAt()).isNotNull();
    }

    @Test
    void getConfig_WhenNoConfigExists_ShouldReturnDefaultWithoutPersisting() {
        AnonymizationConfig config = anonymizationService.getConfig();

        assertThat(config.getMinGroupSize()).isEqualTo(3);
        assertThat(configRepository.count()).isZero();
    }

    @Test
    void setMinGroupSize_WhenConfigExists_ShouldUpdateValueAndTimestamp() {
        Instant before = Instant.now().minusSeconds(60);
        configRepository.save(new AnonymizationConfig(CONFIG_ID, 3, before));

        anonymizationService.setMinGroupSize(5);

        AnonymizationConfig stored = configRepository.findById(CONFIG_ID).orElseThrow();
        assertThat(stored.getMinGroupSize()).isEqualTo(5);
        assertThat(stored.getUpdatedAt()).isAfter(before.plusSeconds(30));
        assertThat(configRepository.count()).isEqualTo(1);
    }

    @Test
    void setMinGroupSize_WhenNoConfigExists_ShouldCreateIt() {
        anonymizationService.setMinGroupSize(5);

        AnonymizationConfig stored = configRepository.findById(CONFIG_ID).orElseThrow();
        assertThat(stored.getMinGroupSize()).isEqualTo(5);
        assertThat(stored.getUpdatedAt()).isNotNull();
    }

    @Test
    void setMinGroupSize_WhenBelowAllowedMinimum_ShouldThrowAndKeepOldValue() {
        saveConfig(5);

        assertThatThrownBy(() -> anonymizationService.setMinGroupSize(2)).isInstanceOf(RuntimeException.class);

        assertThat(anonymizationService.getMinGroupSize()).isEqualTo(5);
    }

    // ---------- evaluateKAnonymity ----------

    @Test
    void evaluateKAnonymity_WhenGroupSizeBelowThreshold_ShouldSuppress() {
        saveConfig(3);

        StatisticResultDTO<Integer> result = anonymizationService.evaluateKAnonymity(42, 2);
        assertThat(result.isSuppressed()).isTrue();
        assertThat(result.getReason()).isEqualTo(SuppressionReason.GROUP_TOO_SMALL);
        assertThat(result.getValue()).isNull();
    }

    @Test
    void evaluateKAnonymity_WhenGroupSizeAtThreshold_ShouldBeVisible() {
        saveConfig(3);
        StatisticResultDTO<Integer> result = anonymizationService.evaluateKAnonymity(42, 3);

        assertVisible(result, 42);
    }

    @Test
    void evaluateKAnonymity_WhenGroupSizeAboveThreshold_ShouldBeVisible() {
        saveConfig(3);

        StatisticResultDTO<Integer> result = anonymizationService.evaluateKAnonymity(42, 10);

        assertVisible(result, 42);
    }

    @Test
    void evaluateKAnonymity_WhenGroupSizeIsZero_ShouldAlwaysBeVisible() {
        saveConfig(3);

        StatisticResultDTO<Integer> result = anonymizationService.evaluateKAnonymity(0, 0);

        assertVisible(result, 0);
    }

    @Test
    void evaluateKAnonymity_WhenThresholdIsRaised_ShouldUseConfiguredThreshold() {
        saveConfig(5);

        assertSuppressed(anonymizationService.evaluateKAnonymity(42, 4));
        assertVisible(anonymizationService.evaluateKAnonymity(42, 5), 42);
    }

    // ---------- evaluateBreakdownKAnonymity: nichts verdeckt ----------

    @Test
    void evaluateBreakdownKAnonymity_WhenAllCategoriesAtOrAboveThreshold_ShouldShowEverything() {
        saveConfig(3);

        BreakdownResultDTO result = evaluate(8, 3);

        assertCategories(result, 8, 3);
        assertVisible(result.total(), 11);
    }

    @Test
    void evaluateBreakdownKAnonymity_WhenOneCategoryIsZeroAndOtherAboveThreshold_ShouldShowEverything() {
        saveConfig(3);

        BreakdownResultDTO result = evaluate(8, 0);

        assertCategories(result, 8, 0);
        assertVisible(result.total(), 8);
    }

    @Test
    void evaluateBreakdownKAnonymity_WhenAllCategoriesAreZero_ShouldShowEverything() {
        saveConfig(3);

        BreakdownResultDTO result = evaluate(0, 0);

        assertCategories(result, 0, 0);
        assertVisible(result.total(), 0);
    }

    @Test
    void evaluateBreakdownKAnonymity_WhenSingleCategoryAboveThreshold_ShouldShowEverything() {
        saveConfig(3);

        BreakdownResultDTO result = evaluate(5);

        assertCategories(result, 5);
        assertVisible(result.total(), 5);
    }

    @Test
    void evaluateBreakdownKAnonymity_WhenEmptyMap_ShouldReturnNoCategoriesAndVisibleZeroTotal() {
        saveConfig(3);

        BreakdownResultDTO result = evaluate();

        assertThat(result.categories()).isEmpty();
        assertVisible(result.total(), 0);
    }

    // ---------- evaluateBreakdownKAnonymity: gesamte Gruppe unter k ----------

    @Test
    void evaluateBreakdownKAnonymity_WhenSingleCategoryBelowThreshold_ShouldSuppressCategoryAndTotal() {
        saveConfig(3);

        BreakdownResultDTO result = evaluate(2);

        assertCategories(result, (Integer) null);
        assertSuppressed(result.total());
    }

    @Test
    void evaluateBreakdownKAnonymity_WhenGroupBelowThresholdAndOtherCategoryIsZero_ShouldSuppressZeroToo() {
        saveConfig(3);

        BreakdownResultDTO result = evaluate(2, 0);

        // Waere die 0 sichtbar, wuesste man, dass alle in der ersten Kategorie sind.
        assertCategories(result, null, null);
        assertSuppressed(result.total());
    }

    @Test
    void evaluateBreakdownKAnonymity_WhenOnePersonInManyCategories_ShouldNotRevealCategory() {
        saveConfig(3);

        BreakdownResultDTO result = evaluate(0, 0, 1, 0, 0);

        assertCategories(result, null, null, null, null, null);
        assertSuppressed(result.total());
    }

    @Test
    void evaluateBreakdownKAnonymity_WhenBothCategoriesBelowThreshold_ShouldSuppressBothAndTotal() {
        saveConfig(3);

        BreakdownResultDTO result = evaluate(1, 1);

        assertCategories(result, null, null);
        assertSuppressed(result.total());
    }

    @Test
    void evaluateBreakdownKAnonymity_WhenGroupExactlyAtThreshold_ShouldKeepZeroVisible() {
        saveConfig(3);

        BreakdownResultDTO allInOneCategory = evaluate(3, 0);
        BreakdownResultDTO spreadOverTwoCategories = evaluate(2, 1, 0);

        assertCategories(allInOneCategory, 3, 0);
        assertVisible(allInOneCategory.total(), 3);
        assertCategories(spreadOverTwoCategories, null, null, 0);
        assertSuppressed(spreadOverTwoCategories.total());
    }

    @Test
    void evaluateBreakdownKAnonymity_WhenThresholdIsRaised_ShouldCheckGroupAgainstConfiguredThreshold() {
        saveConfig(5);

        BreakdownResultDTO result = evaluate(4, 0);

        assertCategories(result, null, null);
        assertSuppressed(result.total());
    }

    // ---------- evaluateBreakdownKAnonymity: eine Kategorie unter k ----------

    @Test
    void evaluateBreakdownKAnonymity_WhenOneOfTwoCategoriesBelowThreshold_ShouldSuppressBothAndTotal() {
        saveConfig(3);

        BreakdownResultDTO result = evaluate(8, 2);

        assertCategories(result, null, null);
        assertSuppressed(result.total());
    }

    @Test
    void evaluateBreakdownKAnonymity_WhenZeroAndLargerCategoryRemain_ShouldSuppressLargerInsteadOfZero() {
        saveConfig(3);

        BreakdownResultDTO result = evaluate(2, 0, 8);

        assertCategories(result, null, 0, null);
        assertSuppressed(result.total());
    }

    // ---------- evaluateBreakdownKAnonymity: Auswahl der zusaetzlichen Kategorie ----------

    @Test
    void evaluateBreakdownKAnonymity_WhenSmallestCategoryIsFurtherAway_ShouldPreferCountOverDistance() {
        saveConfig(3);

        BreakdownResultDTO result = evaluate(1, 10, 4);

        assertCategories(result, null, 10, null);
        assertSuppressed(result.total());
    }

    @Test
    void evaluateBreakdownKAnonymity_WhenTieInSmallestCount_ShouldPickClosestCategory() {
        saveConfig(3);

        // Die naehere Kategorie steht hier hinter der weiter entfernten, damit nicht schon
        // die Reihenfolge allein zum richtigen Ergebnis fuehrt.
        BreakdownResultDTO result = evaluate(5, 10, 5, 1);

        assertCategories(result, 5, 10, null, null);
        assertSuppressed(result.total());
    }

    @Test
    void evaluateBreakdownKAnonymity_WhenTieInCountAndDistance_ShouldPickEarlierCategory() {
        saveConfig(3);

        BreakdownResultDTO result = evaluate(5, 1, 5);

        assertCategories(result, null, null, 5);
        assertSuppressed(result.total());
    }

    // ---------- evaluateBreakdownKAnonymity: mehrere Kategorien unter k ----------

    @Test
    void evaluateBreakdownKAnonymity_WhenTwoOfThreeCategoriesBelowThreshold_ShouldNotSuppressThird() {
        saveConfig(3);

        BreakdownResultDTO result = evaluate(1, 1, 10);

        // Waere die Summe 12 sichtbar: 12 - 10 = 2, also 1 + 1.
        assertCategories(result, null, null, 10);
        assertSuppressed(result.total());
    }

    @Test
    void evaluateBreakdownKAnonymity_WhenAllCategoriesBelowThreshold_ShouldSuppressAllAndTotal() {
        saveConfig(3);

        BreakdownResultDTO result = evaluate(2, 2, 2);

        // Waere die Summe 6 sichtbar, ginge nur 2 + 2 + 2.
        assertCategories(result, null, null, null);
        assertSuppressed(result.total());
    }

    // ---------- evaluateBreakdownKAnonymity: uebergreifend ----------

    @Test
    void evaluateBreakdownKAnonymity_WhenThresholdIsRaised_ShouldUseConfiguredThreshold() {
        saveConfig(5);

        BreakdownResultDTO result = evaluate(4, 5, 9);

        assertCategories(result, null, null, 9);
        assertSuppressed(result.total());
    }

    @Test
    void evaluateBreakdownKAnonymity_WhenTryingAllSmallCombinations_ShouldNeverAllowBackCalculation() {
        // Probiert alle Kombinationen mit 1 bis 4 Kategorien und Werten von 0 bis 6 durch.
        // Ein verdeckter Wert ist nur geschuetzt, wenn zur selben Ausgabe mindestens zwei
        // verschiedene echte Werte passen.
        AnonymizationService service = serviceWithStoredMinGroupSize(3);

        for (int categoryCount = 1; categoryCount <= 4; categoryCount++) {
            Map<String, List<Set<Integer>>> possibleValuesByOutput = new HashMap<>();

            for (int[] counts : allCombinations(categoryCount, 6)) {
                String output = describe(service.evaluateBreakdownKAnonymity(toCategories(counts)));
                List<Set<Integer>> possibleValues = possibleValuesByOutput.computeIfAbsent(output, key -> new ArrayList<>());
                for (int i = 0; i < categoryCount; i++) {
                    if (possibleValues.size() <= i) {
                        possibleValues.add(new HashSet<>());
                    }
                    possibleValues.get(i).add(counts[i]);
                }
            }

            possibleValuesByOutput.forEach((output, possibleValues) -> {
                String[] shownCategories = output.split(" ");
                for (int i = 0; i < possibleValues.size(); i++) {
                    if (shownCategories[i].equals("X")) {
                        assertThat(possibleValues.get(i))
                                .as("Kategorie %d bei Ausgabe '%s'", i + 1, output)
                                .hasSizeGreaterThan(1);
                    }
                }
            });
        }
    }

    // ---------- Hilfsmethoden ----------

    private void saveConfig(int minGroupSize) {
        configRepository.save(new AnonymizationConfig(CONFIG_ID, minGroupSize, Instant.now()));
    }

    private AnonymizationService serviceWithStoredMinGroupSize(int minGroupSize) {
        AnonymizationConfigRepository repository = Mockito.mock(AnonymizationConfigRepository.class);
        Mockito.when(repository.findById(CONFIG_ID))
                .thenReturn(Optional.of(new AnonymizationConfig(CONFIG_ID, minGroupSize, Instant.now())));
        return new AnonymizationService(repository);
    }

    private BreakdownResultDTO evaluate(int... counts) {
        return anonymizationService.evaluateBreakdownKAnonymity(toCategories(counts));
    }

    // Benennt die Kategorien der Reihe nach K1, K2, K3, ...
    private LinkedHashMap<String, Integer> toCategories(int... counts) {
        LinkedHashMap<String, Integer> categories = new LinkedHashMap<>();
        for (int i = 0; i < counts.length; i++) {
            categories.put("K" + (i + 1), counts[i]);
        }
        return categories;
    }

    // Prueft alle Kategorien in Reihenfolge, null steht fuer "verdeckt".
    private void assertCategories(BreakdownResultDTO result, Integer... expected) {
        assertThat(result.categories()).hasSize(expected.length);
        for (int i = 0; i < expected.length; i++) {
            StatisticResultDTO<Integer> category = result.categories().get("K" + (i + 1));
            if (expected[i] == null) {
                assertSuppressed(category);
            } else {
                assertVisible(category, expected[i]);
            }
        }
    }

    private void assertSuppressed(StatisticResultDTO<Integer> result) {
        assertThat(result.isSuppressed()).isTrue();
        assertThat(result.getValue()).isNull();
        assertThat(result.getReason()).isEqualTo(SuppressionReason.GROUP_TOO_SMALL);
    }

    private void assertVisible(StatisticResultDTO<Integer> result, int expectedValue) {
        assertThat(result.isSuppressed()).isFalse();
        assertThat(result.getValue()).isEqualTo(expectedValue);
        assertThat(result.getReason()).isNull();
    }

    private List<int[]> allCombinations(int categoryCount, int maxValue) {
        List<int[]> combinations = new ArrayList<>();
        int base = maxValue + 1;
        int combinationCount = (int) Math.pow(base, categoryCount);
        for (int number = 0; number < combinationCount; number++) {
            int[] counts = new int[categoryCount];
            int rest = number;
            for (int i = 0; i < categoryCount; i++) {
                counts[i] = rest % base;
                rest /= base;
            }
            combinations.add(counts);
        }
        return combinations;
    }

    // Stellt die Ausgabe so dar, wie Lehrende sie sehen, z. B. "X 0 X | X" (zuletzt die Summe).
    private String describe(BreakdownResultDTO result) {
        StringBuilder output = new StringBuilder();
        result.categories().values().forEach(category -> output.append(show(category)).append(" "));
        return output.append("| ").append(show(result.total())).toString();
    }

    private String show(StatisticResultDTO<Integer> result) {
        return result.isSuppressed() ? "X" : String.valueOf(result.getValue());
    }

    // ---------- getConfig / setMinGroupSize ----------

    @Test
    void getConfig_WhenNoConfigExists_ShouldReturnDefaultWithoutPersisting()
    {
        AnonymizationConfig config = anonymizationService.getConfig();

        assertThat(config.getMinGroupSize()).isEqualTo(3);
        assertThat(configRepository.count()).isZero();
    }

    @Test
    void setMinGroupSize_WhenConfigExists_ShouldUpdateValueAndTimestamp()
    {
        configRepository.save(new AnonymizationConfig(1L, 3, Instant.now().minusSeconds(60)));

        AnonymizationConfig updated = anonymizationService.setMinGroupSize(5);

        assertThat(updated.getMinGroupSize()).isEqualTo(5);
        assertThat(anonymizationService.getMinGroupSize()).isEqualTo(5);
    }

    @Test
    void setMinGroupSize_WhenNoConfigExists_ShouldCreateIt()
    {
        anonymizationService.setMinGroupSize(5);

        assertThat(configRepository.findById(1L)).isPresent();
        assertThat(anonymizationService.getMinGroupSize()).isEqualTo(5);
    }

    // ---------- evaluateBreakdownKAnonymity: eine Kategorie unter k ----------

    @Test
    void evaluateBreakdownKAnonymity_WhenOneOfTwoCategoriesBelowThreshold_ShouldSuppressBothAndTotal() {
        saveConfig(3);

        BreakdownResultDTO result = evaluate(8, 2);

        assertCategories(result, null, null);
        assertSuppressed(result.total());
    }

    @Test
    void evaluateBreakdownKAnonymity_WhenZeroAndLargerCategoryRemain_ShouldSuppressLargerInsteadOfZero() {
        saveConfig(3);

        BreakdownResultDTO result = evaluate(2, 0, 8);

        assertCategories(result, null, 0, null);
        assertSuppressed(result.total());
    }

    // ---------- evaluateBreakdownKAnonymity: Auswahl der zusaetzlichen Kategorie ----------

    @Test
    void evaluateBreakdownKAnonymity_WhenSmallestCategoryIsFurtherAway_ShouldPreferCountOverDistance() {
        saveConfig(3);

        BreakdownResultDTO result = evaluate(1, 10, 4);

        assertCategories(result, null, 10, null);
        assertSuppressed(result.total());
    }

    @Test
    void evaluateBreakdownKAnonymity_WhenTieInSmallestCount_ShouldPickClosestCategory() {
        saveConfig(3);

        // Die naehere Kategorie steht hier hinter der weiter entfernten, damit nicht schon
        // die Reihenfolge allein zum richtigen Ergebnis fuehrt.
        BreakdownResultDTO result = evaluate(5, 10, 5, 1);

        assertCategories(result, 5, 10, null, null);
        assertSuppressed(result.total());
    }

    @Test
    void evaluateBreakdownKAnonymity_WhenTieInCountAndDistance_ShouldPickEarlierCategory() {
        saveConfig(3);

        BreakdownResultDTO result = evaluate(5, 1, 5);

        assertCategories(result, null, null, 5);
        assertSuppressed(result.total());
    }

    // ---------- evaluateBreakdownKAnonymity: mehrere Kategorien unter k ----------

    @Test
    void evaluateBreakdownKAnonymity_WhenTwoOfThreeCategoriesBelowThreshold_ShouldNotSuppressThird() {
        saveConfig(3);

        BreakdownResultDTO result = evaluate(1, 1, 10);

        // Waere die Summe 12 sichtbar: 12 - 10 = 2, also 1 + 1.
        assertCategories(result, null, null, 10);
        assertSuppressed(result.total());
    }

    @Test
    void evaluateBreakdownKAnonymity_WhenAllCategoriesBelowThreshold_ShouldSuppressAllAndTotal() {
        saveConfig(3);

        BreakdownResultDTO result = evaluate(2, 2, 2);

        // Waere die Summe 6 sichtbar, ginge nur 2 + 2 + 2.
        assertCategories(result, null, null, null);
        assertSuppressed(result.total());
    }

    // ---------- evaluateBreakdownKAnonymity: uebergreifend ----------

    @Test
    void evaluateBreakdownKAnonymity_WhenThresholdIsRaised_ShouldUseConfiguredThreshold() {
        saveConfig(5);

        BreakdownResultDTO result = evaluate(4, 5, 9);

        assertCategories(result, null, null, 9);
        assertSuppressed(result.total());
    }

    @Test
    void evaluateBreakdownKAnonymity_WhenTryingAllSmallCombinations_ShouldNeverAllowBackCalculation() {
        // Probiert alle Kombinationen mit 1 bis 4 Kategorien und Werten von 0 bis 6 durch.
        // Ein verdeckter Wert ist nur geschuetzt, wenn zur selben Ausgabe mindestens zwei
        // verschiedene echte Werte passen.
        AnonymizationService service = serviceWithStoredMinGroupSize(3);

        for (int categoryCount = 1; categoryCount <= 4; categoryCount++) {
            Map<String, List<Set<Integer>>> possibleValuesByOutput = new HashMap<>();

            for (int[] counts : allCombinations(categoryCount, 6)) {
                String output = describe(service.evaluateBreakdownKAnonymity(toCategories(counts)));
                List<Set<Integer>> possibleValues = possibleValuesByOutput.computeIfAbsent(output, key -> new ArrayList<>());
                for (int i = 0; i < categoryCount; i++) {
                    if (possibleValues.size() <= i) {
                        possibleValues.add(new HashSet<>());
                    }
                    possibleValues.get(i).add(counts[i]);
                }
            }

            possibleValuesByOutput.forEach((output, possibleValues) -> {
                String[] shownCategories = output.split(" ");
                for (int i = 0; i < possibleValues.size(); i++) {
                    if (shownCategories[i].equals("X")) {
                        assertThat(possibleValues.get(i))
                                .as("Kategorie %d bei Ausgabe '%s'", i + 1, output)
                                .hasSizeGreaterThan(1);
                    }
                }
            });
        }
    }

    // ---------- Hilfsmethoden ----------

    private void saveConfig(int minGroupSize) {
        configRepository.save(new AnonymizationConfig(CONFIG_ID, minGroupSize, Instant.now()));
    }

    private AnonymizationService serviceWithStoredMinGroupSize(int minGroupSize) {
        AnonymizationConfigRepository repository = Mockito.mock(AnonymizationConfigRepository.class);
        Mockito.when(repository.findById(CONFIG_ID))
                .thenReturn(Optional.of(new AnonymizationConfig(CONFIG_ID, minGroupSize, Instant.now())));
        return new AnonymizationService(repository);
    }

    private BreakdownResultDTO evaluate(int... counts) {
        return anonymizationService.evaluateBreakdownKAnonymity(toCategories(counts));
    }

    // Benennt die Kategorien der Reihe nach K1, K2, K3, ...
    private LinkedHashMap<String, Integer> toCategories(int... counts) {
        LinkedHashMap<String, Integer> categories = new LinkedHashMap<>();
        for (int i = 0; i < counts.length; i++) {
            categories.put("K" + (i + 1), counts[i]);
        }
        return categories;
    }

    // Prueft alle Kategorien in Reihenfolge, null steht fuer "verdeckt".
    private void assertCategories(BreakdownResultDTO result, Integer... expected) {
        assertThat(result.categories()).hasSize(expected.length);
        for (int i = 0; i < expected.length; i++) {
            StatisticResultDTO<Integer> category = result.categories().get("K" + (i + 1));
            if (expected[i] == null) {
                assertSuppressed(category);
            } else {
                assertVisible(category, expected[i]);
            }
        }
    }

    private void assertSuppressed(StatisticResultDTO<Integer> result) {
        assertThat(result.isSuppressed()).isTrue();
        assertThat(result.getValue()).isNull();
        assertThat(result.getReason()).isEqualTo(SuppressionReason.GROUP_TOO_SMALL);
    }

    private void assertVisible(StatisticResultDTO<Integer> result, int expectedValue) {
        assertThat(result.isSuppressed()).isFalse();
        assertThat(result.getValue()).isEqualTo(expectedValue);
        assertThat(result.getReason()).isNull();
    }

    private List<int[]> allCombinations(int categoryCount, int maxValue) {
        List<int[]> combinations = new ArrayList<>();
        int base = maxValue + 1;
        int combinationCount = (int) Math.pow(base, categoryCount);
        for (int number = 0; number < combinationCount; number++) {
            int[] counts = new int[categoryCount];
            int rest = number;
            for (int i = 0; i < categoryCount; i++) {
                counts[i] = rest % base;
                rest /= base;
            }
            combinations.add(counts);
        }
        return combinations;
    }

    // Stellt die Ausgabe so dar, wie Lehrende sie sehen, z. B. "X 0 X | X" (zuletzt die Summe).
    private String describe(BreakdownResultDTO result) {
        StringBuilder output = new StringBuilder();
        result.categories().values().forEach(category -> output.append(show(category)).append(" "));
        return output.append("| ").append(show(result.total())).toString();
    }

    private String show(StatisticResultDTO<Integer> result) {
        return result.isSuppressed() ? "X" : String.valueOf(result.getValue());
    }
}