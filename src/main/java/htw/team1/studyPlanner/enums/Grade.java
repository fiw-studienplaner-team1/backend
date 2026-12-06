package htw.team1.studyPlanner.enums;

import htw.team1.studyPlanner.exception.InvalidRequestException;

import java.math.BigDecimal;
import java.util.Arrays;

public enum Grade {
    EINS_NULL(new BigDecimal("1.0")),
    EINS_DREI(new BigDecimal("1.3")),
    EINS_SIEBEN(new BigDecimal("1.7")),
    ZWEI_NULL(new BigDecimal("2.0")),
    ZWEI_DREI(new BigDecimal("2.3")),
    ZWEI_SIEBEN(new BigDecimal("2.7")),
    DREI_NULL(new BigDecimal("3.0")),
    DREI_DREI(new BigDecimal("3.3")),
    DREI_SIEBEN(new BigDecimal("3.7")),
    VIER_NULL(new BigDecimal("4.0")),
    FUENF_NULL(new BigDecimal("5.0"));

    private final BigDecimal value;

    Grade(BigDecimal value) {
        this.value = value;
    }

    public BigDecimal getValue() {
        return value;
    }

    public boolean isPassed() {
        return this != FUENF_NULL;
    }

    public static Grade fromValue(BigDecimal value) {
        if (value == null) {
            throw new InvalidRequestException("Note darf nicht null sein.");
        }
        return Arrays.stream(values())
                .filter(g -> g.value.compareTo(value) == 0)
                .findFirst()
                .orElseThrow(() -> new InvalidRequestException(
                        "Ungueltige Note: " + value + ". Erlaubt sind nur die offiziellen Notenstufen (1.0 bis 5.0)."));
    }
}
