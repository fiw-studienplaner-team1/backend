package htw.team1.studyPlanner.auth.dto;

import jakarta.validation.constraints.*;

public record LoginRequestDTO(@NotBlank String email, @NotBlank String password)
{
}
