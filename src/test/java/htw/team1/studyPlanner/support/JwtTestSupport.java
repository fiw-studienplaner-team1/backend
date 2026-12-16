package htw.team1.studyPlanner.support;

import htw.team1.studyPlanner.enums.Role;
import htw.team1.studyPlanner.security.JwtUtil;
import htw.team1.studyPlanner.user.entity.User;
import htw.team1.studyPlanner.user.repository.UserRepository;
import org.springframework.http.HttpHeaders;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.Set;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

public final class JwtTestSupport
{
    private JwtTestSupport()
    {
    }

    public static User createUser(UserRepository userRepository)
    {
        return createUser(userRepository, Set.of(Role.STUDENT));
    }

    public static User createUser(UserRepository userRepository, Set<Role> roles)
    {
        return userRepository.saveAndFlush(new User(
                "test-" + java.util.UUID.randomUUID() + "@example.com",
                "Test Konto",
                "not-used-as-a-password-hash", roles));
    }

    public static MockMvc mockMvcAsUser(WebApplicationContext context, JwtUtil jwtUtil, Long userId)
    {
        String token = jwtUtil.generateToken(userId);
        return MockMvcBuilders.webAppContextSetup(context)
                .addFilters(context.getBean(FilterChainProxy.class))
                .defaultRequest(get("/").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .build();
    }
}