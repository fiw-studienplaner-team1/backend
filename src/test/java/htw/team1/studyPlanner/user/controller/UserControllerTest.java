package htw.team1.studyPlanner.user.controller;

import htw.team1.studyPlanner.enums.Role;
import htw.team1.studyPlanner.security.JwtUtil;
import htw.team1.studyPlanner.support.JwtTestSupport;
import htw.team1.studyPlanner.user.entity.User;
import htw.team1.studyPlanner.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.web.context.WebApplicationContext;

import java.util.Set;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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

    // ---------- ECTS-Ziel: GET und PUT /users/me/target-ects ----------
    // Jeder Test legt sein eigenes Konto an, die Reihenfolge der Tests ist deshalb egal.

    // Gilt fuer alle Konten, auch ohne Studierendenprofil
    @ParameterizedTest
    @EnumSource(Role.class)
    void getTargetEcts_WhenNothingSet_ShouldReturn30(Role role) throws Exception
    {
        expectTargetEcts(mockMvcWithRoles(Set.of(role)), 30);
    }

    // 0 und 50 sind die Grenzen und noch erlaubt
    @ParameterizedTest
    @ValueSource(ints = {0, 25, 50})
    void setTargetEcts_WithValidValue_ShouldSaveAndReturnIt(int targetEcts) throws Exception
    {
        MockMvc client = mockMvcWithRoles(Set.of(Role.STUDENT));

        putTargetEcts(client, "{\"targetEcts\": " + targetEcts + "}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.targetEcts").value(targetEcts));

        expectTargetEcts(client, targetEcts);
    }

    @ParameterizedTest
    @ValueSource(strings = {"{\"targetEcts\": -1}", "{\"targetEcts\": 51}", "{\"targetEcts\": null}", "{}", ""})
    void setTargetEcts_WithInvalidBody_ShouldReturnBadRequestAndKeepValue(String body) throws Exception
    {
        MockMvc client = mockMvcWithRoles(Set.of(Role.STUDENT));
        putTargetEcts(client, "{\"targetEcts\": 20}").andExpect(status().isOk());

        putTargetEcts(client, body).andExpect(status().isBadRequest());

        expectTargetEcts(client, 20);
    }

    @Test
    void setTargetEcts_ShouldNotChangeOtherAccounts() throws Exception
    {
        MockMvc client = mockMvcWithRoles(Set.of(Role.STUDENT));
        MockMvc otherClient = mockMvcWithRoles(Set.of(Role.STUDENT));

        putTargetEcts(client, "{\"targetEcts\": 20}").andExpect(status().isOk());

        expectTargetEcts(otherClient, 30);
    }

    @Test
    void getTargetEcts_WithoutToken_ShouldReturnUnauthorized() throws Exception
    {
        mockMvc.perform(get("/users/me/target-ects"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void setTargetEcts_WithoutToken_ShouldReturnUnauthorized() throws Exception
    {
        putTargetEcts(mockMvc, "{\"targetEcts\": 20}")
                .andExpect(status().isUnauthorized());
    }

    private static ResultActions putTargetEcts(MockMvc client, String body) throws Exception
    {
        return client.perform(put("/users/me/target-ects")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    // Fragt das gespeicherte ECTS-Ziel neu ab und prueft es
    private static void expectTargetEcts(MockMvc client, int expected) throws Exception
    {
        client.perform(get("/users/me/target-ects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.targetEcts").value(expected));
    }

    // Legt ein Konto mit diesen Rollen an und schickt dessen Token bei jeder Anfrage mit
    private MockMvc mockMvcWithRoles(Set<Role> roles)
    {
        User user = userRepository.saveAndFlush(new User(
                "me-" + java.util.UUID.randomUUID() + "@example.com", "Test Konto", "password-hash", roles));
        return JwtTestSupport.mockMvcAsUser(context, jwtUtil, user.getId());
    }
}
