package htw.team1.studyPlanner.statistics.service;

import htw.team1.studyPlanner.enums.ExamStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static htw.team1.studyPlanner.enums.ExamStatus.BESTANDEN;
import static htw.team1.studyPlanner.enums.ExamStatus.NICHT_BESTANDEN;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

// Ohne Spring-Kontext, weil der Service nur rechnet
class StatisticsCalculationServiceTest {

    private static final List<BigDecimal> EXAMPLE_GRADES = grades("1.0", "1.3", "2.0", "2.3", "3.0", "4.0", "5.0");

    private final StatisticsCalculationService service = new StatisticsCalculationService();

    // ---------- Beispiel aus dem Nachweis ----------

    @Test
    void allFigures_WhenExampleGrades_ShouldReturnExpectedValues() {
        assertThat(service.count(EXAMPLE_GRADES)).isEqualTo(7);
        assertValue(service.lowerQuartile(EXAMPLE_GRADES), "1.65");
        assertValue(service.median(EXAMPLE_GRADES), "2.3");
        assertValue(service.upperQuartile(EXAMPLE_GRADES), "3.5");
        assertValue(service.average(EXAMPLE_GRADES), "2.657142857142857");
        assertValue(service.bestGrade(EXAMPLE_GRADES), "1.0");
        assertValue(service.worstGrade(EXAMPLE_GRADES), "5.0");
    }

    @Test
    void allFigures_WhenInputIsUnsorted_ShouldReturnSameValuesAndKeepInputUnchanged() {
        List<BigDecimal> unsorted = grades("4.0", "1.0", "5.0", "2.3", "1.3", "3.0", "2.0");

        assertValue(service.lowerQuartile(unsorted), "1.65");
        assertValue(service.median(unsorted), "2.3");
        assertValue(service.upperQuartile(unsorted), "3.5");
        assertValue(service.bestGrade(unsorted), "1.0");
        assertValue(service.worstGrade(unsorted), "5.0");
        assertThat(unsorted).isEqualTo(grades("4.0", "1.0", "5.0", "2.3", "1.3", "3.0", "2.0"));
    }

    // ---------- Median und Quartile ----------

    @Test
    void quartiles_WhenEvenNumberOfGrades_ShouldInterpolate() {
        List<BigDecimal> grades = grades("1.0", "1.3", "2.0", "2.3");

        assertValue(service.lowerQuartile(grades), "1.225");
        assertValue(service.median(grades), "1.65");
        assertValue(service.upperQuartile(grades), "2.075");
    }

    @Test
    void quartiles_WhenPositionHitsValue_ShouldReturnThatValue() {
        List<BigDecimal> grades = grades("1.0", "2.3", "3.7", "4.0", "5.0");

        assertValue(service.lowerQuartile(grades), "2.3");
        assertValue(service.median(grades), "3.7");
        assertValue(service.upperQuartile(grades), "4.0");
    }

    @Test
    void allFigures_WhenSingleGrade_ShouldReturnThatGrade() {
        List<BigDecimal> grades = grades("2.3");

        assertValue(service.lowerQuartile(grades), "2.3");
        assertValue(service.median(grades), "2.3");
        assertValue(service.upperQuartile(grades), "2.3");
        assertValue(service.average(grades), "2.3");
        assertValue(service.bestGrade(grades), "2.3");
        assertValue(service.worstGrade(grades), "2.3");
    }

    // ---------- Leere Gruppe ----------

    @Test
    void gradeFigures_WhenNoGrades_ShouldReturnEmpty() {
        assertThat(service.lowerQuartile(List.of())).isEmpty();
        assertThat(service.median(List.of())).isEmpty();
        assertThat(service.upperQuartile(List.of())).isEmpty();
        assertThat(service.average(List.of())).isEmpty();
        assertThat(service.bestGrade(List.of())).isEmpty();
        assertThat(service.worstGrade(List.of())).isEmpty();
    }

    @Test
    void countAndDistributions_WhenGroupIsEmpty_ShouldReturnZeros() {
        assertThat(service.count(List.of())).isZero();
        assertThat(service.gradeDistribution(List.of())).hasSize(11).allSatisfy((grade, count) -> assertThat(count).isZero());
        assertThat(service.passFailDistribution(List.of())).hasSize(2).allSatisfy((status, count) -> assertThat(count).isZero());
    }

    // ---------- Quote ----------

    @Test
    void rate_WhenDivisionNeverEnds_ShouldNotRoundForDisplay() {
        assertValue(service.rate(6, 7), "0.8571428571428571");
    }

    @Test
    void rate_WhenPartOfGroup_ShouldReturnShareBetweenZeroAndOne() {
        assertValue(service.rate(9, 12), "0.75");
        assertValue(service.rate(5, 5), "1");
    }

    @Test
    void rate_WhenNobodyOfGroup_ShouldReturnZeroInsteadOfEmpty() {
        assertValue(service.rate(0, 5), "0");
    }

    @Test
    void rate_WhenGroupIsEmpty_ShouldReturnEmpty() {
        assertThat(service.rate(0, 0)).isEmpty();
    }

    @Test
    void rate_WhenNumbersAreImpossible_ShouldThrow() {
        assertThatThrownBy(() -> service.rate(6, 5)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.rate(1, 0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.rate(-1, 5)).isInstanceOf(IllegalArgumentException.class);
    }

    // ---------- Verteilungen ----------

    @Test
    void gradeDistribution_WhenGradesGiven_ShouldCountAllGradeStepsInOrder() {
        var distribution = service.gradeDistribution(grades("5.0", "1.3", "1.3", "2.0"));

        assertThat(distribution.keySet())
                .containsExactly("1.0", "1.3", "1.7", "2.0", "2.3", "2.7", "3.0", "3.3", "3.7", "4.0", "5.0");
        assertThat(distribution.values()).containsExactly(0, 2, 0, 1, 0, 0, 0, 0, 0, 0, 1);
    }

    @Test
    void gradeDistribution_WhenGradeHasOtherScale_ShouldCountItAsSameGrade() {
        assertThat(service.gradeDistribution(grades("2", "2.00")).get("2.0")).isEqualTo(2);
    }

    @Test
    void gradeDistribution_WhenGradeDoesNotExist_ShouldThrow() {
        assertThatThrownBy(() -> service.gradeDistribution(grades("1.5"))).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void passFailDistribution_WhenStatusGiven_ShouldCountBothInOrder() {
        List<ExamStatus> status = List.of(NICHT_BESTANDEN, BESTANDEN, BESTANDEN, BESTANDEN);

        var distribution = service.passFailDistribution(status);

        assertThat(distribution.keySet()).containsExactly("BESTANDEN", "NICHT_BESTANDEN");
        assertThat(distribution.values()).containsExactly(3, 1);
        assertValue(service.rate(distribution.get("BESTANDEN"), service.count(status)), "0.75");
    }

    // ---------- Ungueltige Eingaben ----------

    @Test
    void allFigures_WhenListIsNull_ShouldThrow() {
        assertAllThrowFor(null);
        assertThatThrownBy(() -> service.passFailDistribution(null)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void allFigures_WhenSingleGradeIsNull_ShouldThrow() {
        assertAllThrowFor(Arrays.asList(new BigDecimal("1.0"), null));
        assertThatThrownBy(() -> service.passFailDistribution(Arrays.asList(BESTANDEN, null)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // ---------- Hilfsmethoden ----------

    private static List<BigDecimal> grades(String... values) {
        return Arrays.stream(values).map(BigDecimal::new).toList();
    }

    // Vergleicht nur den Zahlenwert, 2.3 und 2.300 gelten als gleich
    private void assertValue(Optional<BigDecimal> actual, String expected) {
        assertThat(actual).isPresent();
        assertThat(actual.get()).isEqualByComparingTo(expected);
    }

    private void assertAllThrowFor(List<BigDecimal> invalid) {
        assertThatThrownBy(() -> service.count(invalid)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.lowerQuartile(invalid)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.median(invalid)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.upperQuartile(invalid)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.average(invalid)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.bestGrade(invalid)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.worstGrade(invalid)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.gradeDistribution(invalid)).isInstanceOf(IllegalArgumentException.class);
    }
}