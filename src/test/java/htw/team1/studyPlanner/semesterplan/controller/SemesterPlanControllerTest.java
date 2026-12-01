package htw.team1.studyPlanner.semesterplan.controller;

import com.jayway.jsonpath.JsonPath;
import htw.team1.studyPlanner.enrollment.entity.Enrollment;
import htw.team1.studyPlanner.enrollment.repository.EnrollmentRepository;
import htw.team1.studyPlanner.enums.Cycle;
import htw.team1.studyPlanner.module.entity.StudyModule;
import htw.team1.studyPlanner.module.repository.ModuleRepository;
import htw.team1.studyPlanner.moduleoffering.entity.ModuleOffering;
import htw.team1.studyPlanner.moduleoffering.repository.ModuleOfferingRepository;
import htw.team1.studyPlanner.security.JwtUtil;
import htw.team1.studyPlanner.semester.entity.Semester;
import htw.team1.studyPlanner.semester.service.SemesterService;
import htw.team1.studyPlanner.semesterplan.entity.SemesterPlan;
import htw.team1.studyPlanner.semesterplan.repository.SemesterPlanRepository;
import htw.team1.studyPlanner.support.JwtTestSupport;
import htw.team1.studyPlanner.user.entity.User;
import htw.team1.studyPlanner.user.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.context.WebApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SemesterPlanControllerTest
{

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private SemesterPlanRepository semesterplanRepository;
    @Autowired
    private EnrollmentRepository enrollmentRepository;
    @Autowired
    private ModuleOfferingRepository moduleOfferingRepository;
    @Autowired
    private ModuleRepository moduleRepository;
    @Autowired
    private SemesterService semesterService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private WebApplicationContext context;

    private Semester winter;
    private Semester summer;
    private User testUser;
    private User otherUser;

    @BeforeEach
    void setUp()
    {
        cleanUp();
        testUser = JwtTestSupport.createUser(userRepository);
        otherUser = JwtTestSupport.createUser(userRepository);
        mockMvc = JwtTestSupport.mockMvcAsUser(context, jwtUtil, testUser.getId());
        winter = semesterService.getOrCreate(Cycle.WISE, 2030);
        summer = semesterService.getOrCreate(Cycle.SOSE, 2030);
    }

    @AfterEach
    void tearDown()
    {
        cleanUp();
    }

    // Reihenfolge wichtig: erst was auf andere Tabellen zeigt, dann das, worauf gezeigt wird
    private void cleanUp()
    {
        enrollmentRepository.deleteAll();
        semesterplanRepository.deleteAll();
        moduleOfferingRepository.deleteAll();
        moduleRepository.deleteAll();
    }

    private SemesterPlan createPlan(Semester semester)
    {
        SemesterPlan plan = new SemesterPlan();
        plan.setUser(testUser);
        plan.setSemester(semester);
        return semesterplanRepository.save(plan);
    }

    // ---------- Anlegen: POST /semesterplans ----------

    @Test
    void createPlan_WhenSemesterExists_ShouldReturnCreated() throws Exception
    {
        mockMvc.perform(post("/semesterplans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"semesterId\": " + summer.getId() + "}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.semesterId", is(summer.getId().intValue())))
                .andExpect(jsonPath("$.semesterLabel", is("SoSe 2030")))
                .andExpect(jsonPath("$.modules", hasSize(0)));
    }

    @Test
    void createPlan_WhenPlanAlreadyExists_ShouldReturnConflict() throws Exception
    {
        createPlan(summer);

        mockMvc.perform(post("/semesterplans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"semesterId\": " + summer.getId() + "}"))
                .andExpect(status().isConflict());
    }

    @Test
    void createPlan_WhenSemesterUnknown_ShouldReturnNotFound() throws Exception
    {
        mockMvc.perform(post("/semesterplans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"semesterId\": 999999}"))
                .andExpect(status().isNotFound());
    }

    // ---------- Semester hinzufuegen: POST /semesterplans ohne semesterId ----------

    @Test
    void createPlan_WhenNoBodyAndNoPlans_ShouldCreatePlanInCurrentSemester() throws Exception
    {
        String currentLabel = semesterService.getOrCreateCurrentSemester().getSemesterLabel();

        mockMvc.perform(post("/semesterplans"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.semesterLabel", is(currentLabel)))
                .andExpect(jsonPath("$.modules", hasSize(0)));
    }

    @Test
    void createPlan_WhenEmptyJsonBody_ShouldCreatePlanInCurrentSemester() throws Exception
    {
        String currentLabel = semesterService.getOrCreateCurrentSemester().getSemesterLabel();

        // Vorher fuehrte {} zu 500 (findById(null))
        mockMvc.perform(post("/semesterplans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.semesterLabel", is(currentLabel)));
    }

    @Test
    void createPlan_WhenNoBodyAndPlanExists_ShouldCreatePlanInFollowingSemester() throws Exception
    {
        createPlan(winter);

        // WiSe 2030/31 -> SoSe 2031 (Jahreswechsel)
        mockMvc.perform(post("/semesterplans"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.semesterLabel", is("SoSe 2031")));
    }

    @Test
    void createPlan_WhenCalledTwiceWithoutBody_ShouldCreateConsecutiveSemesters() throws Exception
    {
        createPlan(summer);

        mockMvc.perform(post("/semesterplans"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.semesterLabel", is("WiSe 2030/31")));
        mockMvc.perform(post("/semesterplans"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.semesterLabel", is("SoSe 2031")));
    }

    @Test
    void createPlan_WhenSemesterIdOfGap_ShouldFillGapAndSecondTimeReturnConflict() throws Exception
    {
        // Plaene im SoSe 2030 und SoSe 2031, dazwischen fehlt WiSe 2030/31
        createPlan(summer);
        createPlan(semesterService.getOrCreate(Cycle.SOSE, 2031));

        mockMvc.perform(post("/semesterplans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"semesterId\": " + winter.getId() + "}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.semesterLabel", is("WiSe 2030/31")));

        mockMvc.perform(post("/semesterplans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"semesterId\": " + winter.getId() + "}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", containsString("WiSe 2030/31")));
    }

    @Test
    void createPlan_WhenNewPlanCreated_ModuleCanBeEnrolledThere() throws Exception
    {
        // Modul ohne festen Turnus; Angebote gibt es noch keine, die legt der POST an (ensureOfferings)
        StudyModule module = new StudyModule();
        module.setName("Wahlpflicht");
        module.setModuleNumber("T-SPC1");
        module.setShortName("T-SPC1");
        module.setEcts(5);
        module.setWeeklyHours(4);
        module.setCycle(Cycle.SONST);
        moduleRepository.save(module);

        MvcResult created = mockMvc.perform(post("/semesterplans"))
                .andExpect(status().isCreated())
                .andReturn();
        Integer planId = JsonPath.read(created.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(post("/semesterplans/" + planId + "/enrollments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"moduleId\": " + module.getId() + "}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.moduleName", is("Wahlpflicht")));
    }

    // ---------- Laden: GET /semesterplans ----------

    @Test
    void getPlans_WhenNoPlans_ShouldReturnEmptyList() throws Exception
    {
        mockMvc.perform(get("/semesterplans"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void getPlans_ShouldNotReturnPlansOwnedByAnotherUser() throws Exception
    {
        SemesterPlan otherPlan = new SemesterPlan();
        otherPlan.setUser(otherUser);
        otherPlan.setSemester(winter);
        semesterplanRepository.save(otherPlan);

        mockMvc.perform(get("/semesterplans"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void getPlans_WhenPlansExist_ShouldReturnSortedPlansWithModules() throws Exception
    {
        // Arrange: Modul, angeboten im WiSe 2030
        StudyModule module = new StudyModule();
        module.setName("Testmodul");
        module.setModuleNumber("D1");
        module.setShortName("D1");
        module.setRecommendedSemester(1);
        module.setEcts(5);
        module.setWeeklyHours(4);
        moduleRepository.save(module);

        ModuleOffering offering = new ModuleOffering();
        offering.setModule(module);
        offering.setSemester(winter);
        moduleOfferingRepository.save(offering);

        // WiSe-Plan zuerst anlegen (kleinere ID), damit wir sehen, dass nach Semester sortiert wird
        SemesterPlan winterPlan = createPlan(winter);
        createPlan(summer);

        Enrollment enrollment = new Enrollment();
        enrollment.setSemesterPlan(winterPlan);
        enrollment.setModuleOffering(offering);
        enrollmentRepository.save(enrollment);

        // Act + Assert
        mockMvc.perform(get("/semesterplans"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                // SoSe 2030 beginnt im April, also vor WiSe 2030/31
                .andExpect(jsonPath("$[0].semesterLabel", is("SoSe 2030")))
                .andExpect(jsonPath("$[0].modules", hasSize(0)))
                .andExpect(jsonPath("$[1].semesterLabel", is("WiSe 2030/31")))
                .andExpect(jsonPath("$[1].modules", hasSize(1)))
                .andExpect(jsonPath("$[1].modules[0].moduleName", is("Testmodul")))
                .andExpect(jsonPath("$[1].modules[0].ects", is(5)))
                .andExpect(jsonPath("$[1].modules[0].weeklyHours", is(4)));
    }

    // ---------- Entfernen: DELETE /semesterplans/{id} und Luecken im GET ----------

    @Test
    void deletePlan_WhenLastPlanIsEmpty_ShouldReturnNoContentAndRemoveItFromGet() throws Exception
    {
        createPlan(summer);
        SemesterPlan winterPlan = createPlan(winter);

        mockMvc.perform(delete("/semesterplans/" + winterPlan.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/semesterplans"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].semesterLabel", is("SoSe 2030")));
    }

    @Test
    void deletePlan_WhenMiddlePlanIsEmpty_ShouldShowGapInGet() throws Exception
    {
        createPlan(summer);
        SemesterPlan winterPlan = createPlan(winter);
        createPlan(semesterService.getOrCreate(Cycle.SOSE, 2031));

        mockMvc.perform(delete("/semesterplans/" + winterPlan.getId()))
                .andExpect(status().isNoContent());

        // Luecke: id null, aber Semester bekannt, damit das Frontend sie wieder fuellen kann
        mockMvc.perform(get("/semesterplans"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[1].id", nullValue()))
                .andExpect(jsonPath("$[1].semesterId", is(winter.getId().intValue())))
                .andExpect(jsonPath("$[1].semesterLabel", is("WiSe 2030/31")))
                .andExpect(jsonPath("$[1].modules", hasSize(0)));
    }

    @Test
    void deletePlan_WhenGapFilledViaPost_ShouldShowNoGapAnymore() throws Exception
    {
        createPlan(summer);
        SemesterPlan winterPlan = createPlan(winter);
        createPlan(semesterService.getOrCreate(Cycle.SOSE, 2031));
        mockMvc.perform(delete("/semesterplans/" + winterPlan.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/semesterplans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"semesterId\": " + winter.getId() + "}"))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/semesterplans"))
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].id", notNullValue()))
                .andExpect(jsonPath("$[1].id", notNullValue()))
                .andExpect(jsonPath("$[2].id", notNullValue()));
    }

    @Test
    void deletePlan_WhenMiddleRemovedAndPostWithoutBody_ShouldAppendAtEndAndKeepGap() throws Exception
    {
        createPlan(summer);
        SemesterPlan winterPlan = createPlan(winter);
        createPlan(semesterService.getOrCreate(Cycle.SOSE, 2031));
        mockMvc.perform(delete("/semesterplans/" + winterPlan.getId()))
                .andExpect(status().isNoContent());

        // Ohne semesterId wird hinten angehaengt, die Luecke bleibt
        mockMvc.perform(post("/semesterplans"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.semesterLabel", is("WiSe 2031/32")));

        mockMvc.perform(get("/semesterplans"))
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[1].id", nullValue()));
    }

    @Test
    void deletePlan_WhenPlanHasModules_ShouldReturnConflictAndKeepPlan() throws Exception
    {
        StudyModule module = new StudyModule();
        module.setName("Testmodul");
        module.setModuleNumber("T-DEL1");
        module.setShortName("T-DEL1");
        module.setEcts(5);
        module.setWeeklyHours(4);
        moduleRepository.save(module);
        ModuleOffering offering = new ModuleOffering();
        offering.setModule(module);
        offering.setSemester(winter);
        moduleOfferingRepository.save(offering);

        SemesterPlan winterPlan = createPlan(winter);
        Enrollment enrollment = new Enrollment();
        enrollment.setSemesterPlan(winterPlan);
        enrollment.setModuleOffering(offering);
        enrollmentRepository.save(enrollment);

        mockMvc.perform(delete("/semesterplans/" + winterPlan.getId()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", containsString("WiSe 2030/31")))
                .andExpect(jsonPath("$.message", containsString("enthaelt noch Module")));

        assertThat(semesterplanRepository.existsById(winterPlan.getId())).isTrue();
    }

    @Test
    void deletePlan_WhenPlanUnknown_ShouldReturnNotFound() throws Exception
    {
        mockMvc.perform(delete("/semesterplans/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deletePlan_WhenPlanBelongsToOtherStudent_ShouldReturnNotFoundAndKeepPlan() throws Exception
    {
        SemesterPlan otherPlan = new SemesterPlan();
        otherPlan.setUser(otherUser);
        otherPlan.setSemester(winter);
        otherPlan = semesterplanRepository.save(otherPlan);

        mockMvc.perform(delete("/semesterplans/" + otherPlan.getId()))
                .andExpect(status().isNotFound());

        assertThat(semesterplanRepository.existsById(otherPlan.getId())).isTrue();
    }

    @Test
    void deletePlan_WhenIdIsNotANumber_ShouldReturnBadRequest() throws Exception
    {
        mockMvc.perform(delete("/semesterplans/abc"))
                .andExpect(status().isBadRequest());
    }
}
