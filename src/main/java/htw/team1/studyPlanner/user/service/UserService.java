package htw.team1.studyPlanner.user.service;

import htw.team1.studyPlanner.enums.Role;
import htw.team1.studyPlanner.exception.ResourceNotFoundException;
import htw.team1.studyPlanner.user.dto.UserResponseDTO;
import htw.team1.studyPlanner.user.entity.User;
import htw.team1.studyPlanner.user.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService
{

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository)
    {
        this.userRepository = userRepository;
    }

    // Read - Name und Rollen eines Kontos
    public UserResponseDTO findById(Long userId)
    {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Konto nicht gefunden."));

        // Sortiert wie im Enum Role, damit die Reihenfolge immer gleich ist
        List<Role> roles = user.getRoles().stream().sorted().toList();
        return new UserResponseDTO(user.getUsername(), roles);
    }
}
