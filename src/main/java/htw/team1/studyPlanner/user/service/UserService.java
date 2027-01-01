package htw.team1.studyPlanner.user.service;

import htw.team1.studyPlanner.auth.repository.InvitationTokenRepository;
import htw.team1.studyPlanner.enums.AccountStatus;
import htw.team1.studyPlanner.enums.Role;
import htw.team1.studyPlanner.exception.ResourceNotFoundException;
import htw.team1.studyPlanner.lecturer.entity.Lecturer;
import htw.team1.studyPlanner.lecturer.repository.LecturerRepository;
import htw.team1.studyPlanner.user.dto.AccountResponseDTO;
import htw.team1.studyPlanner.user.dto.UserResponseDTO;
import htw.team1.studyPlanner.user.entity.User;
import htw.team1.studyPlanner.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class UserService
{

    private final UserRepository userRepository;
    private final LecturerRepository lecturerRepository;
    private final InvitationTokenRepository invitationTokenRepository;

    public UserService(UserRepository userRepository,
                       LecturerRepository lecturerRepository,
                       InvitationTokenRepository invitationTokenRepository)
    {
        this.userRepository = userRepository;
        this.lecturerRepository = lecturerRepository;
        this.invitationTokenRepository = invitationTokenRepository;
    }

    // Read - Name und Rollen eines Kontos
    public UserResponseDTO findById(Long userId)
    {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Konto nicht gefunden."));

        return new UserResponseDTO(user.getUsername(), sortedRoles(user));
    }

    // Read - alle Konten nach Name sortiert, auf Wunsch nur die mit diesem Status (null = alle)
    // In einer Transaktion, damit die Lehrenden die schon geladenen User wiederverwenden
    @Transactional
    public List<AccountResponseDTO> findAccounts(AccountStatus statusFilter)
    {
        List<User> users = userRepository.findAllByOrderByUsernameAscIdAsc();
        Set<Long> invitedUserIds = invitationTokenRepository.findUserIdsWithOpenInvitation();
        Map<Long, String> titles = new HashMap<>();
        for (Lecturer lecturer : lecturerRepository.findAll())
        {
            titles.put(lecturer.getId(), lecturer.getTitle());
        }

        return users.stream()
                .map(user -> new AccountResponseDTO(user.getId(), titles.get(user.getId()), user.getUsername(),
                        user.getEmailAddress(), sortedRoles(user), statusOf(user, invitedUserIds)))
                .filter(account -> statusFilter == null || account.status() == statusFilter)
                .toList();
    }

    private AccountStatus statusOf(User user, Set<Long> invitedUserIds)
    {
        if (user.getArchivedAt() != null)
            return AccountStatus.ARCHIVED;
        if (invitedUserIds.contains(user.getId()))
            return AccountStatus.INVITED;
        if (user.getEmailVerifiedAt() == null)
            return AccountStatus.UNVERIFIED;
        return AccountStatus.ACTIVE;
    }

    // Sortiert wie im Enum Role, damit die Reihenfolge immer gleich ist
    private List<Role> sortedRoles(User user)
    {
        return user.getRoles().stream().sorted().toList();
    }
}
