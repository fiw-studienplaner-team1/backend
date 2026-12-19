package htw.team1.studyPlanner.module.controller;

import htw.team1.studyPlanner.enums.Cycle;
import htw.team1.studyPlanner.enums.ModuleType;
import htw.team1.studyPlanner.enums.Role;
import htw.team1.studyPlanner.module.entity.ModuleDescription;
import htw.team1.studyPlanner.module.entity.StudyModule;
import htw.team1.studyPlanner.module.repository.ModuleRepository;
import htw.team1.studyPlanner.security.JwtUtil;
import htw.team1.studyPlanner.support.JwtTestSupport;
import htw.team1.studyPlanner.user.entity.User;
import htw.team1.studyPlanner.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.context.WebApplicationContext;

import java.util.Set;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ModuleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ModuleRepository moduleRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private WebApplicationContext context;

    private Long module1Id;
    private Long module2Id;

    @BeforeEach
    void setUp() {
        var user = JwtTestSupport.createUser(userRepository);
        mockMvc = JwtTestSupport.mockMvcAsUser(context, jwtUtil, user.getId());
        moduleRepository.deleteAll();
        StudyModule m1 = createModule("Testmodul Eins", "B1", 1, 5, 4, ModuleType.PFLICHT, Cycle.WISE, "T1");
        m1.setGradable(true);
        m1 = moduleRepository.save(m1);
        StudyModule m2 = moduleRepository.save(createModule("Testmodul Zwei", "B2", 2, 6, 2, ModuleType.WAHLPFLICHT, null, "T2"));
        module1Id = m1.getId();
        module2Id = m2.getId();
    }

    private StudyModule createModule(String name, String moduleNumber, int semester, int ects, int weeklyHours, ModuleType moduleType, Cycle cycle, String shortName) {
        StudyModule module = new StudyModule();
        module.setName(name);
        module.setModuleNumber(moduleNumber);
        module.setRecommendedSemester(semester);
        module.setEcts(ects);
        module.setWeeklyHours(weeklyHours);
        module.setModuleType(moduleType);
        module.setCycle(cycle);
        module.setShortName(shortName);
        return module;
    }

    @Test
    void getAllModules_ShouldReturnOkAndList() throws Exception {
        mockMvc.perform(get("/modules"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @ParameterizedTest
    @EnumSource(Role.class)
    void getAllModules_WithEveryRole_ShouldReturnAllModules(Role role) throws Exception
    {
        User user = JwtTestSupport.createUser(userRepository, Set.of(role));

        JwtTestSupport.mockMvcAsUser(context, jwtUtil, user.getId()).perform(get("/modules"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void getModuleById_WhenExists_ShouldReturnOkAndModule() throws Exception {
        mockMvc.perform(get("/modules/" + module2Id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Testmodul Zwei")))
                .andExpect(jsonPath("$.moduleNumber", is("B2")))
                .andExpect(jsonPath("$.shortName", is("T2")))
                .andExpect(jsonPath("$.recommendedSemester", is(2)))
                .andExpect(jsonPath("$.ects", is(6)))
                .andExpect(jsonPath("$.weeklyHours", is(2)))
                .andExpect(jsonPath("$.moduleType", is("WAHLPFLICHT")))
                .andExpect(jsonPath("$.cycle").value(org.hamcrest.Matchers.nullValue()));
    }

    @Test
    void getModuleById_WhenGradable_ShouldReturnGradableTrue() throws Exception {
        mockMvc.perform(get("/modules/" + module1Id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gradable", is(true)));
    }

    @Test
    void getModuleById_WhenNotGradable_ShouldReturnGradableFalse() throws Exception {
        mockMvc.perform(get("/modules/" + module2Id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gradable", is(false)));
    }

    @Test
    void getModuleByIdIncludingDescription_ShouldContainGradable() throws Exception {
        mockMvc.perform(get("/modules/" + module1Id + "/details"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.module.gradable", is(true)));
    }

    @Test
    void getModuleById_WhenUnknown_ShouldReturnNotFound() throws Exception {
        mockMvc.perform(get("/modules/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getModuleById_ShouldNotContainDescription() throws Exception {
        mockMvc.perform(get("/modules/" + module1Id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.moduleDescription").doesNotExist());
    }

    @Test
    void getModuleByIdIncludingDescription_WhenExists_ShouldReturnModuleAndDescription() throws Exception {
        StudyModule module = createModule("Testmodul Drei", "B3", 1, 5, 4, ModuleType.PFLICHT, Cycle.WISE, "T3");
        ModuleDescription description = new ModuleDescription();
        description.setLearningContent("Variablen und Datentypen\nObjektorientierung");
        description.setTools("Java");
        module.setModuleDescription(description);
        Long moduleId = moduleRepository.save(module).getId();

        mockMvc.perform(get("/modules/" + moduleId + "/details"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.module.name", is("Testmodul Drei")))
                .andExpect(jsonPath("$.module.moduleNumber", is("B3")))
                .andExpect(jsonPath("$.module.shortName", is("T3")))
                .andExpect(jsonPath("$.moduleDescription.learningContent", hasSize(2)))
                .andExpect(jsonPath("$.moduleDescription.learningContent[0]", is("Variablen und Datentypen")))
                .andExpect(jsonPath("$.moduleDescription.learningContent[1]", is("Objektorientierung")))
                .andExpect(jsonPath("$.moduleDescription.tools", hasSize(1)))
                .andExpect(jsonPath("$.moduleDescription.tools[0]", is("Java")))
                .andExpect(jsonPath("$.moduleDescription.practicalSkills", hasSize(0)))
                .andExpect(jsonPath("$.moduleDescription.methodologicalCompetence", hasSize(0)));
    }

    @Test
    void getModuleByIdIncludingDescription_WhenNoDescription_ShouldReturnEmptyLists() throws Exception {
        mockMvc.perform(get("/modules/" + module2Id + "/details"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.module.name", is("Testmodul Zwei")))
                .andExpect(jsonPath("$.moduleDescription.learningContent", hasSize(0)))
                .andExpect(jsonPath("$.moduleDescription.tools", hasSize(0)))
                .andExpect(jsonPath("$.moduleDescription.practicalSkills", hasSize(0)))
                .andExpect(jsonPath("$.moduleDescription.methodologicalCompetence", hasSize(0)));
    }

    @Test
    void getModuleByIdIncludingDescription_WhenUnknown_ShouldReturnNotFound() throws Exception {
        mockMvc.perform(get("/modules/999/details"))
                .andExpect(status().isNotFound());
    }

    assertEquals(1, 2);
}
