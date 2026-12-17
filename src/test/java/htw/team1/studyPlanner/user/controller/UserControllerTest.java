package htw.team1.studyPlanner.user.controller;

import htw.team1.studyPlanner.enums.Role;
import htw.team1.studyPlanner.security.JwtUtil;
import htw.team1.studyPlanner.support.JwtTestSupport;
import htw.team1.studyPlanner.user.entity.User;
import htw.team1.studyPlanner.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.context.WebApplicationContext;

import java.util.Set;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class UserControllerTest
{
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private WebApplicationContext context;

    @Test
    void getCurrentUser_WithOneRole_ShouldReturnNameAndRole() throws Exception
    {
        mockMvcWithRoles(Set.of(Role.LECTURER)).perform(get("/users/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("Test Konto"))
                .andExpect(jsonPath("$.roles", contains("LECTURER")))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void getCurrentUser_WithSeveralRoles_ShouldReturnAllRolesInFixedOrder() throws Exception
    {
        mockMvcWithRoles(Set.of(Role.ADMIN, Role.LECTURER)).perform(get("/users/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roles", contains("LECTURER", "ADMIN")));
    }

    @Test
    void getCurrentUser_WithoutToken_ShouldReturnUnauthorized() throws Exception
    {
        mockMvc.perform(get("/users/me"))
                .andExpect(status().isUnauthorized());
    }

    // Legt ein Konto mit diesen Rollen an und schickt dessen Token bei jeder Anfrage mit
    private MockMvc mockMvcWithRoles(Set<Role> roles)
    {
        User user = userRepository.saveAndFlush(new User(
                "me-" + java.util.UUID.randomUUID() + "@example.com", "Test Konto", "password-hash", roles));
        return JwtTestSupport.mockMvcAsUser(context, jwtUtil, user.getId());
    }
}
