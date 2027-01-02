package htw.team1.studyPlanner.statistics.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;

import java.time.Instant;

@Entity
public class AnonymizationConfig {

    public static final int MIN_ALLOWED_GROUP_SIZE = 3;
    // Schuetzt vor Tippfehlern
    public static final int MAX_ALLOWED_GROUP_SIZE = 10;

    @Id
    private Long id;
    @Min(MIN_ALLOWED_GROUP_SIZE)
    @Max(MAX_ALLOWED_GROUP_SIZE)
    private int minGroupSize;
    private Instant updatedAt;  // Falls k mal geaendert wird, kann der Zeitpunkt nachvollzogen werden

    protected AnonymizationConfig() {
        // für JPA - beim Erstellen ist aufgefallen: wir nutzen nicht ueberall protected. Habe es hier aber mal gemacht, da nur für Hibernate.
    }

    public AnonymizationConfig(Long id, int minGroupSize, Instant updatedAt) {
        this.id = id;
        this.minGroupSize = minGroupSize;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public int getMinGroupSize() {
        return minGroupSize;
    }

    public void setMinGroupSize(int minGroupSize) {
        this.minGroupSize = minGroupSize;
        this.updatedAt = Instant.now();
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}