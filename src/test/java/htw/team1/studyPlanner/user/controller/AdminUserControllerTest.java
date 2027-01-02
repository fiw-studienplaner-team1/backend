package htw.team1.studyPlanner.user.controller;

import htw.team1.studyPlanner.auth.entity.InvitationToken;
import htw.team1.studyPlanner.auth.repository.InvitationTokenRepository;
import htw.team1.studyPlanner.enums.Role;
import htw.team1.studyPlanner.lecturer.entity.Lecturer;
import htw.team1.studyPlanner.lecturer.repository.LecturerRepository;
import htw.team1.studyPlanner.security.JwtUtil;
import htw.team1.studyPlanner.support.JwtTestSupport;
import htw.team1.studyPlanner.user.entity.User;
import htw.team1.studyPlanner.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDateTime;
import java.util.Set;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AdminUserControllerTest
{
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private WebApplicationContext context;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private LecturerRepository lecturerRepository;
    @Autowired
    private InvitationTokenRepository tokenRepository;

    private MockMvc admin;

    // Je ein Konto pro Status
    @BeforeEach
    void setUp()
    {
        admin = mockMvcWithRole(Role.ADMIN);

        User invited = createUser("invited@example.com", Role.LECTURER);
        lecturerRepository.save(new Lecturer(invited, "Prof. Dr.", "Anna", "Muster"));
        saveInvitation(invited);

        createUser("unverified@example.com", Role.STUDENT);

        User active = createUser("active@example.com", Role.STUDENT);
        active.setEmailVerifiedAt(LocalDateTime.now());

        // Archiviert geht vor eingeladen
        User archived = createUser("archived@example.com", Role.LECTURER);
        archived.setArchivedAt(LocalDateTime.now());
        saveInvitation(archived);
    }

    @Test
    void getAccounts_WithoutFilter_ShouldReturnEveryAccountWithStatus() throws Exception
    {
        admin.perform(get("/admin/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.email=='invited@example.com')].status", contains("INVITED")))
                .andExpect(jsonPath("$[?(@.email=='invited@example.com')].title", contains("Prof. Dr.")))
                .andExpect(jsonPath("$[?(@.email=='invited@example.com')].roles[0]", contains("LECTURER")))
                .andExpect(jsonPath("$[?(@.email=='unverified@example.com')].status", contains("UNVERIFIED")))
                .andExpect(jsonPath("$[?(@.email=='active@example.com')].status", contains("ACTIVE")))
                .andExpect(jsonPath("$[?(@.email=='archived@example.com')].status", contains("ARCHIVED")))
                .andExpect(jsonPath("$[0].password").doesNotExist());
    }

    @ParameterizedTest
    @CsvSource({"INVITED,invited", "UNVERIFIED,unverified", "ACTIVE,active", "ARCHIVED,archived"})
    void getAccounts_WithFilter_ShouldReturnOnlyThisStatus(String status, String name) throws Exception
    {
        admin.perform(get("/admin/users").param("status", status))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].status", everyItem(is(status))))
                .andExpect(jsonPath("$[*].email", hasItem(name + "@example.com")));
    }

    @Test
    void getAccounts_WithUnknownStatus_ShouldReturnBadRequest() throws Exception
    {
        admin.perform(get("/admin/users").param("status", "UNBEKANNT")).andExpect(status().isBadRequest());
    }

    @ParameterizedTest
    @EnumSource(value = Role.class, names = {"STUDENT", "LECTURER"})
    void getAccounts_WithoutAdminRole_ShouldReturnForbidden(Role role) throws Exception
    {
        mockMvcWithRole(role).perform(get("/admin/users")).andExpect(status().isForbidden());
    }

    @Test
    void getAccounts_WithoutToken_ShouldReturnUnauthorized() throws Exception
    {
        mockMvc.perform(get("/admin/users")).andExpect(status().isUnauthorized());
    }

    private User createUser(String email, Role role)
    {
        return userRepository.saveAndFlush(new User(email, "Test Konto", "password-hash", Set.of(role)));
    }

    private void saveInvitation(User user)
    {
        InvitationToken invitation = new InvitationToken(user);
        invitation.renew("hash-" + user.getId(), LocalDateTime.now().plusDays(7));
        tokenRepository.saveAndFlush(invitation);
    }

    private MockMvc mockMvcWithRole(Role role)
    {
        User user = JwtTestSupport.createUser(userRepository, Set.of(role));
        return JwtTestSupport.mockMvcAsUser(context, jwtUtil, user.getId());
    }
}
