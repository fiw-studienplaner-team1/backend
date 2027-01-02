package htw.team1.studyPlanner.lecturer.service;

import htw.team1.studyPlanner.auth.service.CredentialRules;
import htw.team1.studyPlanner.auth.service.InvitationService;
import htw.team1.studyPlanner.enums.AccountStatus;
import htw.team1.studyPlanner.enums.Role;
import htw.team1.studyPlanner.exception.ConflictException;
import htw.team1.studyPlanner.exception.InvalidRequestException;
import htw.team1.studyPlanner.lecturer.dto.LecturerRequestDTO;
import htw.team1.studyPlanner.lecturer.entity.Lecturer;
import htw.team1.studyPlanner.lecturer.repository.LecturerRepository;
import htw.team1.studyPlanner.user.dto.AccountResponseDTO;
import htw.team1.studyPlanner.user.entity.User;
import htw.team1.studyPlanner.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@Service
public class LecturerService
{
    // STUDENT fehlt bewusst: Dafuer braeuchte das Konto auch ein Studienprofil (Tabelle students)
    private static final Set<Role> ALLOWED_ADDITIONAL_ROLES = EnumSet.of(Role.ADMIN);

    private final UserRepository userRepository;
    private final LecturerRepository lecturerRepository;
    private final InvitationService invitationService;

    public LecturerService(UserRepository userRepository,
                           LecturerRepository lecturerRepository,
                           InvitationService invitationService)
    {
        this.userRepository = userRepository;
        this.lecturerRepository = lecturerRepository;
        this.invitationService = invitationService;
    }

    // Create - legt ein Konto fuer Lehrende an und verschickt die Einladung
    @Transactional
    public AccountResponseDTO createAndInvite(LecturerRequestDTO req)
    {
        Set<Role> roles = EnumSet.of(Role.LECTURER);
        if (req.additionalRoles() != null)
        {
            for (Role role : req.additionalRoles())
            {
                if (role == null || !ALLOWED_ADDITIONAL_ROLES.contains(role))
                    throw new InvalidRequestException("additionalRoles: Zusätzlich ist nur die Rolle ADMIN möglich.");
                roles.add(role);
            }
        }
        String email = CredentialRules.normalizeEmail(req.email());
        if (userRepository.existsByEmailAddress(email))
            throw new ConflictException("Zu dieser E-Mail-Adresse gibt es schon ein Konto.");

        String title = req.title() == null || req.title().isBlank() ? null : req.title().trim();
        String firstName = req.firstName().trim();
        String lastName = req.lastName().trim();
        User user = userRepository.save(new User(email, firstName + " " + lastName,
                invitationService.unusablePasswordHash(), roles));
        lecturerRepository.save(new Lecturer(user, title, firstName, lastName));
        invitationService.invite(user);

        return new AccountResponseDTO(user.getId(), title, user.getUsername(), email,
                List.copyOf(roles), AccountStatus.INVITED);
    }
}
