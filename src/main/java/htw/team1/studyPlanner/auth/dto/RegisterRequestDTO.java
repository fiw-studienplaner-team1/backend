package htw.team1.studyPlanner.auth.dto;

import htw.team1.studyPlanner.enums.Cycle;
import jakarta.validation.constraints.*;

public record RegisterRequestDTO(
        @NotBlank String username,
        @NotNull Cycle matriculationCycle,
        @NotNull Integer matriculationYear,
        @NotBlank
        @Email @Pattern(regexp = "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$", message = "Bitte eine gültige E-Mail-Adresse eingeben")
        String email, //___@___.___
        @NotBlank @Size(min = 8) String password,
        @NotBlank String passwordRepeat)
{}
