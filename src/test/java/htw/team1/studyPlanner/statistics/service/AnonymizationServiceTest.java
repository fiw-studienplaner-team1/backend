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
import java.util.LinkedHashMap;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class AnonymizationServiceTest {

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

    private void saveConfig(int minGroupSize) {
        configRepository.save(new AnonymizationConfig(1L, minGroupSize, Instant.now()));
    }

    // --- getMinGroupSize ---

    @Test
    void getMinGroupSize_WhenConfigured_ShouldReturnConfiguredValue() {
        saveConfig(5);
        assertThat(anonymizationService.getMinGroupSize()).isEqualTo(5);
    }

    @Test
    void getMinGroupSize_WhenConfigMissing_ShouldFallBackToDefault() {
        assertThat(anonymizationService.getMinGroupSize())
                .isEqualTo(AnonymizationConfig.MIN_ALLOWED_GROUP_SIZE);
    }

    @Test
    void getMinGroupSize_WhenStoredValueBelowAllowedMinimum_ShouldFallBackToDefault() {
        // Simuliert einen kaputten Datensatz (z. B. durch ein manuelles SQL-Update an der
        // Bean-Validation vorbei), ohne wirklich einen ungueltigen Wert in die DB zu schreiben -
        // das wuerde die @Min-Validierung auf AnonymizationConfig ohnehin verhindern.
        AnonymizationConfigRepository brokenConfigRepository = Mockito.mock(AnonymizationConfigRepository.class);
        Mockito.when(brokenConfigRepository.findById(1L))
                .thenReturn(Optional.of(new AnonymizationConfig(1L, 1, Instant.now())));
        AnonymizationService serviceWithBrokenConfig = new AnonymizationService(brokenConfigRepository);

        assertThat(serviceWithBrokenConfig.getMinGroupSize())
                .isEqualTo(AnonymizationConfig.MIN_ALLOWED_GROUP_SIZE);
    }

    @Test
    void getMinGroupSize_WhenStoredValueEqualsAllowedMinimum_ShouldReturnStoredValue() {
        saveConfig(AnonymizationConfig.MIN_ALLOWED_GROUP_SIZE);
        assertThat(anonymizationService.getMinGroupSize())
                .isEqualTo(AnonymizationConfig.MIN_ALLOWED_GROUP_SIZE);
    }

    // --- evaluateKAnonymity ---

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
        assertThat(result.isSuppressed()).isFalse();
        assertThat(result.getValue()).isEqualTo(42);
    }

    @Test
    void evaluateKAnonymity_WhenGroupSizeAboveThreshold_ShouldBeVisible() {
        saveConfig(3);
        StatisticResultDTO<Integer> result = anonymizationService.evaluateKAnonymity(42, 10);
        assertThat(result.isSuppressed()).isFalse();
    }

    @Test
    void evaluateKAnonymity_WhenGroupSizeIsZero_ShouldAlwaysBeVisible() {
        saveConfig(3);
        StatisticResultDTO<Integer> result = anonymizationService.evaluateKAnonymity(0, 0);
        assertThat(result.isSuppressed()).isFalse();
        assertThat(result.getValue()).isEqualTo(0);
    }

    // --- evaluateBreakdownKAnonymity ---

    @Test
    void evaluateBreakdownKAnonymity_WhenAllCategoriesAboveThreshold_ShouldAllBeVisible() {
        saveConfig(3);
        LinkedHashMap<String, Integer> counts = new LinkedHashMap<>();
        counts.put("BESTANDEN", 8);
        counts.put("NICHT_BESTANDEN", 5);

        BreakdownResultDTO result = anonymizationService.evaluateBreakdownKAnonymity(counts);

        assertThat(result.categories().get("BESTANDEN").getValue()).isEqualTo(8);
        assertThat(result.categories().get("NICHT_BESTANDEN").getValue()).isEqualTo(5);
        assertThat(result.total().isSuppressed()).isFalse();
        assertThat(result.total().getValue()).isEqualTo(13);
    }

    @Test
    void evaluateBreakdownKAnonymity_WhenExactlyOneCategoryBelowThreshold_ShouldSuppressBothCategoriesButNotTotal() {
        saveConfig(3);
        LinkedHashMap<String, Integer> counts = new LinkedHashMap<>();
        counts.put("BESTANDEN", 8);
        counts.put("NICHT_BESTANDEN", 2);

        BreakdownResultDTO result = anonymizationService.evaluateBreakdownKAnonymity(counts);

        // Nur 2 Kategorien insgesamt -> die "zusaetzliche" Kategorie ist zwangslaeufig
        // die andere, am Ende sind beide verdeckt.
        assertThat(result.categories().get("BESTANDEN").isSuppressed()).isTrue();
        assertThat(result.categories().get("NICHT_BESTANDEN").isSuppressed()).isTrue();
        // Alle Kategorien verdeckt UND mehr als eine Kategorie vorhanden -> Summe bleibt sichtbar.
        assertThat(result.total().isSuppressed()).isFalse();
        assertThat(result.total().getValue()).isEqualTo(10);
    }

    @Test
    void evaluateBreakdownKAnonymity_WhenTwoOfSeveralCategoriesBelowThreshold_ShouldSuppressTotal() {
        saveConfig(3);
        LinkedHashMap<String, Integer> counts = new LinkedHashMap<>();
        counts.put("EINS", 1);
        counts.put("ZWEI", 1);
        counts.put("DREI", 10);

        BreakdownResultDTO result = anonymizationService.evaluateBreakdownKAnonymity(counts);

        assertThat(result.categories().get("EINS").isSuppressed()).isTrue();
        assertThat(result.categories().get("ZWEI").isSuppressed()).isTrue();
        assertThat(result.categories().get("DREI").isSuppressed()).isFalse();
        assertThat(result.categories().get("DREI").getValue()).isEqualTo(10);
        // Nur ein Teil der Kategorien verdeckt -> Summe muss zusaetzlich verdeckt werden,
        // sonst waere sie durch 12 - 10 = 2 und den bekannten Wertebereich {1,2} je Kategorie
        // eindeutig auf EINS=1, ZWEI=1 zurueckrechenbar.
        assertThat(result.total().isSuppressed()).isTrue();
    }

    @Test
    void evaluateBreakdownKAnonymity_WhenZeroCountCategoryPresent_ShouldNeverSuppressZeroButStillSuppressTotal() {
        saveConfig(3);
        LinkedHashMap<String, Integer> counts = new LinkedHashMap<>();
        counts.put("EINS", 2);
        counts.put("ZWEI", 0);
        counts.put("DREI", 8);

        BreakdownResultDTO result = anonymizationService.evaluateBreakdownKAnonymity(counts);

        assertThat(result.categories().get("EINS").isSuppressed()).isTrue();
        assertThat(result.categories().get("ZWEI").isSuppressed()).isFalse();
        assertThat(result.categories().get("ZWEI").getValue()).isEqualTo(0);
        assertThat(result.categories().get("DREI").isSuppressed()).isTrue();
        assertThat(result.total().isSuppressed()).isTrue();
    }

    @Test
    void evaluateBreakdownKAnonymity_WhenTieInSmallestCount_ShouldPickPositionallyClosestCategory() {
        saveConfig(3);
        LinkedHashMap<String, Integer> counts = new LinkedHashMap<>();
        counts.put("EINS", 10);
        counts.put("ZWEI", 1);
        counts.put("DREI", 5);
        counts.put("VIER", 5);

        BreakdownResultDTO result = anonymizationService.evaluateBreakdownKAnonymity(counts);

        assertThat(result.categories().get("ZWEI").isSuppressed()).isTrue();
        // DREI und VIER haben beide Anzahl 5 (Gleichstand) - DREI liegt positional naeher an ZWEI.
        assertThat(result.categories().get("DREI").isSuppressed()).isTrue();
        assertThat(result.categories().get("VIER").isSuppressed()).isFalse();
        assertThat(result.categories().get("EINS").isSuppressed()).isFalse();
        assertThat(result.total().isSuppressed()).isTrue();
    }

    @Test
    void evaluateBreakdownKAnonymity_WhenSingleCategoryBelowThreshold_ShouldSuppressCategoryAndTotal() {
        saveConfig(3);
        LinkedHashMap<String, Integer> counts = new LinkedHashMap<>();
        counts.put("EINS", 2);

        BreakdownResultDTO result = anonymizationService.evaluateBreakdownKAnonymity(counts);

        assertThat(result.categories().get("EINS").isSuppressed()).isTrue();
        // Sonderfall: bei genau einer Kategorie ist die Summe identisch mit dem versteckten
        // Wert - deshalb bleibt sie trotz "alle Kategorien verdeckt" ebenfalls verdeckt.
        assertThat(result.total().isSuppressed()).isTrue();
    }

    @Test
    void evaluateBreakdownKAnonymity_WhenSingleCategoryAtOrAboveThreshold_ShouldBeVisible() {
        saveConfig(3);
        LinkedHashMap<String, Integer> counts = new LinkedHashMap<>();
        counts.put("EINS", 5);

        BreakdownResultDTO result = anonymizationService.evaluateBreakdownKAnonymity(counts);

        assertThat(result.categories().get("EINS").isSuppressed()).isFalse();
        assertThat(result.total().isSuppressed()).isFalse();
        assertThat(result.total().getValue()).isEqualTo(5);
    }

    @Test
    void evaluateBreakdownKAnonymity_WhenEmptyMap_ShouldReturnEmptyResultWithVisibleZeroTotal() {
        saveConfig(3);
        LinkedHashMap<String, Integer> counts = new LinkedHashMap<>();

        BreakdownResultDTO result = anonymizationService.evaluateBreakdownKAnonymity(counts);

        assertThat(result.categories()).isEmpty();
        assertThat(result.total().isSuppressed()).isFalse();
        assertThat(result.total().getValue()).isEqualTo(0);
    }
}