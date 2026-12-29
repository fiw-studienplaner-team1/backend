package htw.team1.studyPlanner.statistics.service;

import htw.team1.studyPlanner.enums.SuppressionReason;
import htw.team1.studyPlanner.statistics.dto.StatisticResultDTO;
import htw.team1.studyPlanner.statistics.entity.AnonymizationConfig;
import htw.team1.studyPlanner.statistics.repository.AnonymizationConfigRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Instant;
import java.util.LinkedHashMap;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class AnonymizationServiceTest
{

    @Autowired
    private AnonymizationService anonymizationService;

    @Autowired
    private AnonymizationConfigRepository configRepository;

    @BeforeEach
    void setUp()
    {
        configRepository.deleteAll();
    }

    // ---------- getMinGroupSize ----------

    @Test
    void getMinGroupSize_WhenNoConfigExists_ShouldReturnDefault()
    {
        assertThat(anonymizationService.getMinGroupSize()).isEqualTo(3);
    }

    @Test
    void getMinGroupSize_WhenConfigExists_ShouldReturnConfiguredValue()
    {
        configRepository.save(new AnonymizationConfig(1L, 5, Instant.now()));

        assertThat(anonymizationService.getMinGroupSize()).isEqualTo(5);
    }

    // ---------- evaluateKAnonymity ----------

    @Test
    void evaluateKAnonymity_WhenGroupSizeAtMinGroupSize_ShouldReturnVisible()
    {
        StatisticResultDTO<Integer> result = anonymizationService.evaluateKAnonymity(42, 3);

        assertThat(result.isSuppressed()).isFalse();
        assertThat(result.getValue()).isEqualTo(42);
        assertThat(result.getReason()).isNull();
    }

    @Test
    void evaluateKAnonymity_WhenGroupSizeBelowMinGroupSize_ShouldReturnSuppressed()
    {
        StatisticResultDTO<Integer> result = anonymizationService.evaluateKAnonymity(42, 2);

        assertThat(result.isSuppressed()).isTrue();
        assertThat(result.getValue()).isNull();
        assertThat(result.getReason()).isEqualTo(SuppressionReason.GROUP_TOO_SMALL);
    }

    @Test
    void evaluateKAnonymity_WhenGroupSizeIsZero_ShouldReturnVisible()
    {
        // Ausnahme aus dem Konzept: eine leere Gruppe darf immer angezeigt werden
        StatisticResultDTO<Integer> result = anonymizationService.evaluateKAnonymity(0, 0);

        assertThat(result.isSuppressed()).isFalse();
        assertThat(result.getValue()).isEqualTo(0);
    }

    // ---------- evaluateBreakdownKAnonymity ----------

    @Test
    void evaluateBreakdownKAnonymity_WhenAllCategoriesAtOrAboveMinGroupSize_ShouldReturnAllVisible()
    {
        LinkedHashMap<String, Integer> counts = new LinkedHashMap<>();
        counts.put("BESTANDEN", 8);
        counts.put("NICHT_BESTANDEN", 5);

        LinkedHashMap<String, StatisticResultDTO<Integer>> result = anonymizationService.evaluateBreakdownKAnonymity(counts);

        assertThat(result.get("BESTANDEN").isSuppressed()).isFalse();
        assertThat(result.get("BESTANDEN").getValue()).isEqualTo(8);
        assertThat(result.get("NICHT_BESTANDEN").isSuppressed()).isFalse();
        assertThat(result.get("NICHT_BESTANDEN").getValue()).isEqualTo(5);
    }

    @Test
    void evaluateBreakdownKAnonymity_WhenExactlyOneCategoryBelowMinGroupSize_ShouldAlsoSuppressSmallestOtherCategory()
    {
        // NICHT_BESTANDEN liegt unter k=3. Allein waere das rueckrechenbar (10 - 8 = 2),
        // deshalb muss zusaetzlich die kleinste verbleibende Kategorie verdeckt werden.
        LinkedHashMap<String, Integer> counts = new LinkedHashMap<>();
        counts.put("BESTANDEN", 8);
        counts.put("NICHT_BESTANDEN", 2);

        LinkedHashMap<String, StatisticResultDTO<Integer>> result = anonymizationService.evaluateBreakdownKAnonymity(counts);

        assertThat(result.get("NICHT_BESTANDEN").isSuppressed()).isTrue();
        assertThat(result.get("BESTANDEN").isSuppressed()).isTrue();
    }

    @Test
    void evaluateBreakdownKAnonymity_WhenTwoCategoriesAlreadyBelowMinGroupSize_ShouldNotSuppressFurtherCategories()
    {
        LinkedHashMap<String, Integer> counts = new LinkedHashMap<>();
        counts.put("BESTANDEN", 1);
        counts.put("NICHT_BESTANDEN", 2);
        counts.put("ABGEBROCHEN", 10);

        LinkedHashMap<String, StatisticResultDTO<Integer>> result = anonymizationService.evaluateBreakdownKAnonymity(counts);

        assertThat(result.get("BESTANDEN").isSuppressed()).isTrue();
        assertThat(result.get("NICHT_BESTANDEN").isSuppressed()).isTrue();
        assertThat(result.get("ABGEBROCHEN").isSuppressed()).isFalse();
        assertThat(result.get("ABGEBROCHEN").getValue()).isEqualTo(10);
    }

    @Test
    void evaluateBreakdownKAnonymity_WhenCategoryCountIsZero_ShouldNotBeSuppressedAndNotTriggerAdditionalSuppression()
    {
        // Eine 0 verraet keine Einzelperson und darf immer sichtbar bleiben.
        LinkedHashMap<String, Integer> counts = new LinkedHashMap<>();
        counts.put("BESTANDEN", 8);
        counts.put("NICHT_BESTANDEN", 0);

        LinkedHashMap<String, StatisticResultDTO<Integer>> result = anonymizationService.evaluateBreakdownKAnonymity(counts);

        assertThat(result.get("NICHT_BESTANDEN").isSuppressed()).isFalse();
        assertThat(result.get("NICHT_BESTANDEN").getValue()).isEqualTo(0);
        assertThat(result.get("BESTANDEN").isSuppressed()).isFalse();
    }

    @Test
    void evaluateBreakdownKAnonymity_WhenTieInSmallestCount_ShouldSuppressCategoryClosestInPosition()
    {
        // ZWEI liegt als einzige unter k. Unter den verbleibenden sichtbaren Kategorien
        // haben DREI und VIER beide die kleinste Anzahl (5) - DREI liegt naeher an ZWEI
        // (Index 1 zu 2) als VIER (Index 1 zu 3) und muss deshalb zusaetzlich verdeckt werden.
        LinkedHashMap<String, Integer> counts = new LinkedHashMap<>();
        counts.put("EINS", 10);
        counts.put("ZWEI", 1);
        counts.put("DREI", 5);
        counts.put("VIER", 5);

        LinkedHashMap<String, StatisticResultDTO<Integer>> result = anonymizationService.evaluateBreakdownKAnonymity(counts);

        assertThat(result.get("ZWEI").isSuppressed()).isTrue();
        assertThat(result.get("DREI").isSuppressed()).isTrue();
        assertThat(result.get("VIER").isSuppressed()).isFalse();
        assertThat(result.get("EINS").isSuppressed()).isFalse();
    }

    // ---------- Grenzfaelle ----------

    @Test
    void evaluateKAnonymity_WhenGroupSizeIsNegative_ShouldReturnVisible()
    {
        // Negative Gruppengroessen sollten nie vorkommen, werden aber wie 0 behandelt
        // (die Pruefung greift nur bei groupSize > 0), statt einen Fehler zu werfen.
        StatisticResultDTO<Integer> result = anonymizationService.evaluateKAnonymity(42, -1);

        assertThat(result.isSuppressed()).isFalse();
        assertThat(result.getValue()).isEqualTo(42);
    }

    @Test
    void evaluateBreakdownKAnonymity_WhenMapIsEmpty_ShouldReturnEmptyMap()
    {
        LinkedHashMap<String, Integer> counts = new LinkedHashMap<>();

        LinkedHashMap<String, StatisticResultDTO<Integer>> result = anonymizationService.evaluateBreakdownKAnonymity(counts);

        assertThat(result).isEmpty();
    }

    @Test
    void evaluateBreakdownKAnonymity_WhenOnlyOneCategoryBelowMinGroupSize_ShouldSuppressOnlyThatCategory()
    {
        // Nur eine Kategorie -> keine komplementaere Sperrung moeglich, da es nichts gibt,
        // wogegen man zurueckrechnen koennte.
        LinkedHashMap<String, Integer> counts = new LinkedHashMap<>();
        counts.put("BESTANDEN", 2);

        LinkedHashMap<String, StatisticResultDTO<Integer>> result = anonymizationService.evaluateBreakdownKAnonymity(counts);

        assertThat(result.get("BESTANDEN").isSuppressed()).isTrue();
        assertThat(result).hasSize(1);
    }

    @Test
    void evaluateBreakdownKAnonymity_WhenOnlyOneCategoryAtOrAboveMinGroupSize_ShouldReturnVisible()
    {
        LinkedHashMap<String, Integer> counts = new LinkedHashMap<>();
        counts.put("BESTANDEN", 10);

        LinkedHashMap<String, StatisticResultDTO<Integer>> result = anonymizationService.evaluateBreakdownKAnonymity(counts);

        assertThat(result.get("BESTANDEN").isSuppressed()).isFalse();
        assertThat(result.get("BESTANDEN").getValue()).isEqualTo(10);
    }
}