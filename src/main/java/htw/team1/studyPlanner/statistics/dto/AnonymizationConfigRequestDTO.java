package htw.team1.studyPlanner.statistics.dto;

import jakarta.validation.constraints.Min;

// Body fuer PUT /admin/anonymization-config
public record AnonymizationConfigRequestDTO(
        @Min(value = 3, message = "Die Mindestgruppengroesse darf nicht unter den Standardwert 3 gesetzt werden.")
        int minGroupSize)
{}