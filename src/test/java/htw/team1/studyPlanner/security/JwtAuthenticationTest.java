package htw.team1.studyPlanner.security;

import htw.team1.studyPlanner.enums.Role;
import htw.team1.studyPlanner.support.JwtTestSupport;
import htw.team1.studyPlanner.user.entity.User;
import htw.team1.studyPlanner.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class JwtAuthenticationTest
{
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private WebApplicationContext context;
    @Value("${app.jwt.secret}")
    private String secret;

    private User user;

    @BeforeEach
    void setUp()
    {
        user = JwtTestSupport.createUser(userRepository);
        mockMvc = JwtTestSupport.mockMvcAsUser(context, jwtUtil, user.getId());
    }

    @Test
    void protectedEndpoint_WithoutToken_ShouldReturnUnauthorized() throws Exception
    {
        // Eigenes MockMvc ohne Default-Token
        MockMvc anonymous = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(context.getBean(FilterChainProxy.class))
                .build();

        anonymous.perform(get("/semesterplans"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void protectedEndpoint_WithValidToken_ShouldReturnOk() throws Exception
    {
        mockMvc.perform(get("/semesterplans"))
                .andExpect(status().isOk());
    }

    @Test
    void protectedEndpoint_WithArchivedUserToken_ShouldReturnUnauthorized() throws Exception
    {
        user.setArchivedAt(LocalDateTime.now());
        userRepository.saveAndFlush(user);

        mockMvc.perform(get("/semesterplans"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void protectedEndpoint_WithDeletedUserToken_ShouldReturnUnauthorized() throws Exception
    {
        userRepository.delete(user);
        userRepository.flush();

        mockMvc.perform(get("/semesterplans"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void protectedEndpoint_WithManipulatedToken_ShouldReturnUnauthorized() throws Exception
    {
        String token = jwtUtil.generateToken(user.getId());
        int payloadStart = token.indexOf('.') + 1;
        char replacement = token.charAt(payloadStart) == 'A' ? 'B' : 'A';
        String manipulatedToken = token.substring(0, payloadStart) + replacement + token.substring(payloadStart + 1);

        mockMvc.perform(withBearer(get("/semesterplans"), manipulatedToken))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void protectedEndpoint_WithExpiredToken_ShouldReturnUnauthorized() throws Exception
    {
        String expiredToken = new JwtUtil(secret, -1000).generateToken(user.getId());

        mockMvc.perform(withBearer(get("/semesterplans"), expiredToken))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void filter_WithSeveralRoles_ShouldPassRolesToSpringSecurity() throws Exception
    {
        User lecturerAdmin = userRepository.saveAndFlush(new User(
                "filter-" + java.util.UUID.randomUUID() + "@example.com", "Test Lehrende", "password-hash",
                Set.of(Role.LECTURER, Role.ADMIN)));
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer " + jwtUtil.generateToken(lecturerAdmin.getId()));
        List<String> authorities = new ArrayList<>();

        try
        {
            // Statt des Controllers merkt sich der Test, welche Rollen nach dem Filter gesetzt sind
            new JwtAuthenticationFilter(jwtUtil, userRepository).doFilter(request, new MockHttpServletResponse(),
                    (req, res) -> SecurityContextHolder.getContext().getAuthentication().getAuthorities()
                            .forEach(authority -> authorities.add(authority.getAuthority())));
        } finally
        {
            SecurityContextHolder.clearContext();
        }

        assertThat(authorities).containsExactlyInAnyOrder("ROLE_LECTURER", "ROLE_ADMIN");
    }

    private static MockHttpServletRequestBuilder withBearer(MockHttpServletRequestBuilder request, String token)
    {
        return request.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
    }
}