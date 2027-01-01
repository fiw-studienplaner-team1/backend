package htw.team1.studyPlanner.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record VerifyEmailRequestDTO(@NotBlank String token)
{
}
