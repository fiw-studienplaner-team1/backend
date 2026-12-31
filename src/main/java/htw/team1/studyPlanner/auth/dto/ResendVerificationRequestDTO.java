package htw.team1.studyPlanner.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ResendVerificationRequestDTO(@NotBlank @Email String email)
{
}
