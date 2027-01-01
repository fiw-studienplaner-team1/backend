package htw.team1.studyPlanner.statistics.dto;

import htw.team1.studyPlanner.enums.SuppressionReason;

public class StatisticResultDTO<T> {

    private final T value;
    private final boolean suppressed;
    private final SuppressionReason reason;

    private StatisticResultDTO(T value, boolean suppressed, SuppressionReason reason) {
        this.value = value;
        this.suppressed = suppressed;
        this.reason = reason;
    }

    public static <T> StatisticResultDTO<T> visible(T value) {
        return new StatisticResultDTO<>(value, false, null);
    }

    public static <T> StatisticResultDTO<T> suppressed(SuppressionReason reason) {
        return new StatisticResultDTO<>(null, true, reason);
    }

    public T getValue() {
        return value;
    }

    public boolean isSuppressed() {
        return suppressed;
    }

    public SuppressionReason getReason() {
        return reason;
    }
}