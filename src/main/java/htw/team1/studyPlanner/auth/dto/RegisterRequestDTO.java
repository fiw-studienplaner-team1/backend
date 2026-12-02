package htw.team1.studyPlanner.auth.dto;

import htw.team1.studyPlanner.enums.Cycle;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

public record RegisterRequestDTO(
        @Schema(example = "Anna")
        @NotBlank String username,

        @Schema(example = "WISE")
        @NotNull Cycle matriculationCycle,

        @Schema(example = "2025")
        @NotNull Integer matriculationYear,

        @Schema(example = "anna@htw-berlin.de")
        @NotBlank
        @Email
        @Pattern(regexp = "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$", message = "Bitte eine gültige E-Mail-Adresse eingeben")
        String email,

        @Schema(example = "passwort123")
        @NotBlank @Size(min = 8) String password,

        @Schema(example = "passwort123")
        @NotBlank String passwordRepeat)
{}
