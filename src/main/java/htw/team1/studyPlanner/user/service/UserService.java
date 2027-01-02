package htw.team1.studyPlanner.user.service;

import htw.team1.studyPlanner.enums.Role;
import htw.team1.studyPlanner.exception.InvalidRequestException;
import htw.team1.studyPlanner.exception.ResourceNotFoundException;
import htw.team1.studyPlanner.user.dto.TargetEctsRequestDTO;
import htw.team1.studyPlanner.user.dto.TargetEctsResponseDTO;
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
        User user = getUser(userId);

        // Sortiert wie im Enum Role, damit die Reihenfolge immer gleich ist
        List<Role> roles = user.getRoles().stream().sorted().toList();
        return new UserResponseDTO(user.getUsername(), roles);
    }

    // ---------- ECTS-Ziel ----------

    // Allgemeines ECTS-Ziel pro Semester des angemeldeten Kontos
    public TargetEctsResponseDTO getTargetEcts(Long userId)
    {
        User user = getUser(userId);
        return new TargetEctsResponseDTO(user.getTargetEcts());
    }

    // Aendert das allgemeine ECTS-Ziel des angemeldeten Kontos. Erlaubt sind 0 bis 50, sonst 400 Bad Request
    public TargetEctsResponseDTO setTargetEcts(Long userId, TargetEctsRequestDTO request)
    {
        if (request == null || request.targetEcts() == null)
        {
            throw new InvalidRequestException("targetEcts fehlt im Request-Body.");
        }
        if (request.targetEcts() < 0 || request.targetEcts() > 50)
        {
            throw new InvalidRequestException("targetEcts muss zwischen 0 und 50 liegen.");
        }

        User user = getUser(userId);
        user.setTargetEcts(request.targetEcts());
        return new TargetEctsResponseDTO(userRepository.save(user).getTargetEcts());
    }

    // ---------- Intern ----------

    // Konto laden, sonst 404 Not Found
    private User getUser(Long userId)
    {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Konto nicht gefunden."));
    }
}
