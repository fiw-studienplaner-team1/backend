package htw.team1.studyPlanner.statistics.controller;

import htw.team1.studyPlanner.enums.Role;
import htw.team1.studyPlanner.security.JwtUtil;
import htw.team1.studyPlanner.statistics.entity.AnonymizationConfig;
import htw.team1.studyPlanner.statistics.repository.AnonymizationConfigRepository;
import htw.team1.studyPlanner.support.JwtTestSupport;
import htw.team1.studyPlanner.user.entity.User;
import htw.team1.studyPlanner.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.Instant;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AnonymizationConfigControllerTest
{

    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private AnonymizationConfigRepository configRepository;
    @Autowired
    private WebApplicationContext context;

    @BeforeEach
    void setUp()
    {
        configRepository.deleteAll();
        configRepository.save(new AnonymizationConfig(1L, 3, Instant.now()));
    }

    @Test
    void getConfig_AsAdmin_ShouldReturnOk() throws Exception
    {
        User admin = JwtTestSupport.createUser(userRepository, Set.of(Role.ADMIN));
        MockMvc mockMvc = JwtTestSupport.mockMvcAsUser(context, jwtUtil, admin.getId());

        mockMvc.perform(get("/admin/anonymization-config"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.minGroupSize").value(3));
    }

    @Test
    void getConfig_AsLecturer_ShouldReturnForbidden() throws Exception
    {
        User lecturer = JwtTestSupport.createUser(userRepository, Set.of(Role.LECTURER));
        MockMvc mockMvc = JwtTestSupport.mockMvcAsUser(context, jwtUtil, lecturer.getId());

        mockMvc.perform(get("/admin/anonymization-config"))
                .andExpect(status().isForbidden());
    }

    @Test
    void getConfig_AsStudent_ShouldReturnForbidden() throws Exception
    {
        User student = JwtTestSupport.createUser(userRepository, Set.of(Role.STUDENT));
        MockMvc mockMvc = JwtTestSupport.mockMvcAsUser(context, jwtUtil, student.getId());

        mockMvc.perform(get("/admin/anonymization-config"))
                .andExpect(status().isForbidden());
    }

    @Test
    void updateConfig_AsAdmin_ShouldChangeValueImmediately() throws Exception
    {
        User admin = JwtTestSupport.createUser(userRepository, Set.of(Role.ADMIN));
        MockMvc mockMvc = JwtTestSupport.mockMvcAsUser(context, jwtUtil, admin.getId());

        mockMvc.perform(put("/admin/anonymization-config")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"minGroupSize\": 5}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.minGroupSize").value(5));

        mockMvc.perform(get("/admin/anonymization-config"))
                .andExpect(jsonPath("$.minGroupSize").value(5));
    }

    @Test
    void updateConfig_WithValueBelowThree_ShouldReturnBadRequest() throws Exception
    {
        User admin = JwtTestSupport.createUser(userRepository, Set.of(Role.ADMIN));
        MockMvc mockMvc = JwtTestSupport.mockMvcAsUser(context, jwtUtil, admin.getId());

        mockMvc.perform(put("/admin/anonymization-config")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"minGroupSize\": 2}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateConfig_AsStudent_ShouldReturnForbidden() throws Exception
    {
        User student = JwtTestSupport.createUser(userRepository, Set.of(Role.STUDENT));
        MockMvc mockMvc = JwtTestSupport.mockMvcAsUser(context, jwtUtil, student.getId());

        mockMvc.perform(put("/admin/anonymization-config")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"minGroupSize\": 5}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void updateConfig_WithNegativeValue_ShouldReturnBadRequest() throws Exception
    {
        User admin = JwtTestSupport.createUser(userRepository, Set.of(Role.ADMIN));
        MockMvc mockMvc = JwtTestSupport.mockMvcAsUser(context, jwtUtil, admin.getId());

        mockMvc.perform(put("/admin/anonymization-config")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"minGroupSize\": -1}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateConfig_AsLecturer_ShouldReturnForbidden() throws Exception
    {
        User lecturer = JwtTestSupport.createUser(userRepository, Set.of(Role.LECTURER));
        MockMvc mockMvc = JwtTestSupport.mockMvcAsUser(context, jwtUtil, lecturer.getId());

        mockMvc.perform(put("/admin/anonymization-config")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"minGroupSize\": 5}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void updateConfig_WithMaximumValue_ShouldReturnOk() throws Exception
    {
        User admin = JwtTestSupport.createUser(userRepository, Set.of(Role.ADMIN));
        MockMvc mockMvc = JwtTestSupport.mockMvcAsUser(context, jwtUtil, admin.getId());

        mockMvc.perform(put("/admin/anonymization-config")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"minGroupSize\": 10}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.minGroupSize").value(10));
    }

    @Test
    void updateConfig_WithValueAboveMaximum_ShouldReturnBadRequest() throws Exception
    {
        User admin = JwtTestSupport.createUser(userRepository, Set.of(Role.ADMIN));
        MockMvc mockMvc = JwtTestSupport.mockMvcAsUser(context, jwtUtil, admin.getId());

        mockMvc.perform(put("/admin/anonymization-config")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"minGroupSize\": 11}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getConfig_WithoutToken_ShouldReturnUnauthorized() throws Exception
    {
        mockMvcWithoutToken().perform(get("/admin/anonymization-config"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void updateConfig_WithoutToken_ShouldReturnUnauthorizedAndKeepOldValue() throws Exception
    {
        mockMvcWithoutToken().perform(put("/admin/anonymization-config")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"minGroupSize\": 5}"))
                .andExpect(status().isUnauthorized());

        assertThat(configRepository.findById(1L).orElseThrow().getMinGroupSize()).isEqualTo(3);
    }

    // Eigenes MockMvc ohne Default-Token, aber mit den echten Security-Filtern
    private MockMvc mockMvcWithoutToken()
    {
        return MockMvcBuilders.webAppContextSetup(context)
                .addFilters(context.getBean(FilterChainProxy.class))
                .build();
    }
}