package htw.team1.studyPlanner.statistics.dto;

import htw.team1.studyPlanner.statistics.entity.AnonymizationConfig;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record AnonymizationConfigRequestDTO(
        // Grenzen kommen aus AnonymizationConfig
        @Min(value = AnonymizationConfig.MIN_ALLOWED_GROUP_SIZE,
                message = "Die Mindestgruppengroesse darf nicht unter " + AnonymizationConfig.MIN_ALLOWED_GROUP_SIZE + " liegen.")
        @Max(value = AnonymizationConfig.MAX_ALLOWED_GROUP_SIZE,
                message = "Die Mindestgruppengroesse darf nicht ueber " + AnonymizationConfig.MAX_ALLOWED_GROUP_SIZE + " liegen.")
        int minGroupSize
) {
}