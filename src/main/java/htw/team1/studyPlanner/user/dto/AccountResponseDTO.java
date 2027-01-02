package htw.team1.studyPlanner.user.dto;

import htw.team1.studyPlanner.enums.AccountStatus;
import htw.team1.studyPlanner.enums.Role;

import java.util.List;

// Ein Konto, wie Admins es auf der Seite "Benutzer & Rollen" sehen. title ist nur bei Lehrenden gesetzt.
public record AccountResponseDTO(Long id, String title, String username, String email,
                                 List<Role> roles, AccountStatus status)
{
}
