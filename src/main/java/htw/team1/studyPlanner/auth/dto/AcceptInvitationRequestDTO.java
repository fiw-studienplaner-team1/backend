package htw.team1.studyPlanner.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AcceptInvitationRequestDTO(
        @NotBlank String token,

        @Schema(example = "passwort123")
        @NotNull
        @Size(min = 8, max = 64, message = "Das Passwort muss zwischen 8 und 64 Zeichen lang sein.")
        String password,

        @Schema(example = "passwort123")
        @NotBlank String passwordRepeat)
{
}
