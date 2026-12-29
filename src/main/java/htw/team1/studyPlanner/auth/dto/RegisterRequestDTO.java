package htw.team1.studyPlanner.auth.dto;

import htw.team1.studyPlanner.enums.Cycle;
import htw.team1.studyPlanner.enums.StudyMode;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

public record RegisterRequestDTO(
        @Schema(example = "Anna")
        @NotBlank String username,

        @Schema(example = "WISE")
        @NotNull Cycle matriculationCycle,

        @Schema(example = "2025")
        @Min(value = 2000, message = "Das Jahr des Studienbeginns ist ungültig.")
        @NotNull Integer matriculationYear,

        // Studienform (Vollzeit/Teilzeit), Pflichtfeld. Aendert nichts an der Regelstudienzeit,
        // ist nur eine Angabe fuer die Statistik.
        @Schema(example = "VOLLZEIT")
        @NotNull StudyMode studyMode,

        @Schema(example = "anna@htw-berlin.de")
        @NotBlank
        @Email
        @Pattern(regexp = "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$", message = "Bitte eine gültige E-Mail-Adresse eingeben")
        String email,

        @Schema(example = "passwort123")
        @Size(min = 8, max = 64, message = "Das Passwort muss zwischen 8 und 64 Zeichen lang sein.")
        String password,

        @Schema(example = "passwort123")
        @NotBlank String passwordRepeat)
{}
