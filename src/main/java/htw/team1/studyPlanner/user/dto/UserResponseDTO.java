package htw.team1.studyPlanner.user.dto;

import htw.team1.studyPlanner.enums.Role;

import java.util.List;

// Das angemeldete Konto, wie es das Frontend sieht. Ohne Passwort und E-Mail.
public record UserResponseDTO(String username, List<Role> roles)
{
}
