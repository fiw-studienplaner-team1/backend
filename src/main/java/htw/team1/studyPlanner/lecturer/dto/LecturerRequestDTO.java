package htw.team1.studyPlanner.lecturer.dto;

import htw.team1.studyPlanner.enums.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Set;

// Body fuer POST /admin/lecturers
public record LecturerRequestDTO(
        @Schema(example = "Prof. Dr.")
        @Size(max = 50, message = "Der Titel darf höchstens 50 Zeichen lang sein.")
        String title,

        @Schema(example = "Anna")
        @NotBlank(message = "Bitte einen Vornamen eingeben")
        @Size(max = 100, message = "Der Vorname darf höchstens 100 Zeichen lang sein.")
        String firstName,

        @Schema(example = "Muster")
        @NotBlank(message = "Bitte einen Nachnamen eingeben")
        @Size(max = 100, message = "Der Nachname darf höchstens 100 Zeichen lang sein.")
        String lastName,

        @Schema(example = "anna.muster@htw-berlin.de")
        @NotBlank(message = "Bitte eine E-Mail-Adresse eingeben")
        @Size(max = 255, message = "Die E-Mail-Adresse darf höchstens 255 Zeichen lang sein.")
        @Email(message = "Bitte eine gültige E-Mail-Adresse eingeben")
        @Pattern(regexp = "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$", message = "Bitte eine gültige E-Mail-Adresse eingeben")
        String email,

        // Rollen zusaetzlich zu LECTURER, darf fehlen. Erlaubt ist nur ADMIN.
        @Schema(example = "[\"ADMIN\"]")
        Set<Role> additionalRoles)
{
}
