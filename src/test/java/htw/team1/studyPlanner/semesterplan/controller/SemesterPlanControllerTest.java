package htw.team1.studyPlanner.semesterplan.controller;

import com.jayway.jsonpath.JsonPath;
import htw.team1.studyPlanner.enrollment.entity.Enrollment;
import htw.team1.studyPlanner.enrollment.repository.EnrollmentRepository;
import htw.team1.studyPlanner.enums.Cycle;
import htw.team1.studyPlanner.enums.ExamStatus;
import htw.team1.studyPlanner.enums.Role;
import htw.team1.studyPlanner.enums.SemesterPlanType;
import htw.team1.studyPlanner.examAttempt.entity.ExamAttempt;
import htw.team1.studyPlanner.examAttempt.repository.ExamAttemptRepository; // NEU
import htw.team1.studyPlanner.module.entity.StudyModule;
import htw.team1.studyPlanner.module.repository.ModuleRepository;
import htw.team1.studyPlanner.moduleoffering.entity.ModuleOffering;
import htw.team1.studyPlanner.moduleoffering.repository.ModuleOfferingRepository;
import htw.team1.studyPlanner.security.JwtUtil;
import htw.team1.studyPlanner.semester.entity.Semester;
import htw.team1.studyPlanner.semester.service.SemesterService;
import htw.team1.studyPlanner.semesterplan.entity.SemesterPlan;
import htw.team1.studyPlanner.semesterplan.repository.SemesterPlanRepository;
import htw.team1.studyPlanner.student.entity.Student;
import htw.team1.studyPlanner.student.repository.StudentRepository;
import htw.team1.studyPlanner.support.JwtTestSupport;
import htw.team1.studyPlanner.user.entity.User;
import htw.team1.studyPlanner.user.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SemesterPlanControllerTest {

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
    @Autowired
    private ExamAttemptRepository examAttemptRepository;
    @Autowired
    private StudentRepository studentRepository;

    private Semester winter;
    private Semester summer;
    private User testUser;
    private User otherUser;

    @BeforeEach
    void setUp() {
        cleanUp();
        testUser = JwtTestSupport.createUser(userRepository);
        otherUser = JwtTestSupport.createUser(userRepository);
        mockMvc = JwtTestSupport.mockMvcAsUser(context, jwtUtil, testUser.getId());
        winter = semesterService.getOrCreate(Cycle.WISE, 2030);
        summer = semesterService.getOrCreate(Cycle.SOSE, 2030);
    }

    @AfterEach
    void tearDown() {
        cleanUp();
    }

    // Reihenfolge wichtig: erst was auf andere Tabellen zeigt, dann das, worauf gezeigt wird
    private void cleanUp() {
        examAttemptRepository.deleteAll();
        enrollmentRepository.deleteAll();
        semesterplanRepository.deleteAll();
        moduleOfferingRepository.deleteAll();
        moduleRepository.deleteAll();
        // Studierendenprofile zeigen auf ihr Startsemester. Bleiben sie liegen, schlaegt
        // semesterRepository.deleteAll() in anderen Testklassen fehl (je nach Testreihenfolge/OS).
        studentRepository.deleteAll();
    }

    private SemesterPlan createPlan(Semester semester) {
        SemesterPlan plan = new SemesterPlan();
        plan.setUser(testUser);
        plan.setSemester(semester);
        return semesterplanRepository.save(plan);
    }

    // NEU (ganze Methode, Helfer fuer die Plan-leeren-Tests)
    private StudyModule createModule(String name, String moduleNumber) {
        StudyModule module = new StudyModule();
        module.setName(name);
        module.setModuleNumber(moduleNumber);
        module.setShortName(moduleNumber);
        module.setEcts(5);
        module.setWeeklyHours(4);
        return moduleRepository.save(module);
    }

    // NEU (ganze Methode)
    private ModuleOffering createOffering(StudyModule module, Semester semester) {
        ModuleOffering offering = new ModuleOffering();
        offering.setModule(module);
        offering.setSemester(semester);
        return moduleOfferingRepository.save(offering);
    }

    // NEU (ganze Methode)
    private Enrollment createEnrollment(SemesterPlan plan, ModuleOffering offering) {
        Enrollment enrollment = new Enrollment();
        enrollment.setSemesterPlan(plan);
        enrollment.setModuleOffering(offering);
        return enrollmentRepository.save(enrollment);
    }

    // NEU (ganze Methode)
    private void createExamAttempt(Enrollment enrollment) {
        ExamAttempt attempt = new ExamAttempt();
        attempt.setEnrollment(enrollment);
        attempt.setAttemptNumber(1);
        attempt.setStatus(ExamStatus.BESTANDEN);
        examAttemptRepository.save(attempt);
    }

    // ---------- Anlegen: POST /semesterplans ----------

    @Test
    void createPlan_WhenSemesterExists_ShouldReturnCreated() throws Exception {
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
    void createPlan_WhenPlanAlreadyExists_ShouldReturnConflict() throws Exception {
        createPlan(summer);

        mockMvc.perform(post("/semesterplans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"semesterId\": " + summer.getId() + "}"))
                .andExpect(status().isConflict());
    }

    @Test
    void createPlan_WhenSemesterUnknown_ShouldReturnNotFound() throws Exception {
        mockMvc.perform(post("/semesterplans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"semesterId\": 999999}"))
                .andExpect(status().isNotFound());
    }

    // ---------- Semester hinzufuegen: POST /semesterplans ohne semesterId ----------

    @Test
    void createPlan_WhenNoBodyAndNoPlans_ShouldCreatePlanInCurrentSemester() throws Exception {
        String currentLabel = semesterService.getOrCreateCurrentSemester().getSemesterLabel();

        mockMvc.perform(post("/semesterplans"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.semesterLabel", is(currentLabel)))
                .andExpect(jsonPath("$.modules", hasSize(0)));
    }

    @Test
    void createPlan_WhenEmptyJsonBody_ShouldCreatePlanInCurrentSemester() throws Exception {
        String currentLabel = semesterService.getOrCreateCurrentSemester().getSemesterLabel();

        // Vorher fuehrte {} zu 500 (findById(null))
        mockMvc.perform(post("/semesterplans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.semesterLabel", is(currentLabel)));
    }

    @Test
    void createPlan_WhenNoBodyAndPlanExists_ShouldCreatePlanInFollowingSemester() throws Exception {
        createPlan(winter);

        // WiSe 2030/31 -> SoSe 2031 (Jahreswechsel)
        mockMvc.perform(post("/semesterplans"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.semesterLabel", is("SoSe 2031")));
    }

    @Test
    void createPlan_WhenCalledTwiceWithoutBody_ShouldCreateConsecutiveSemesters() throws Exception {
        createPlan(summer);

        mockMvc.perform(post("/semesterplans"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.semesterLabel", is("WiSe 2030/31")));
        mockMvc.perform(post("/semesterplans"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.semesterLabel", is("SoSe 2031")));
    }

    @Test
    void createPlan_WhenSemesterIdOfGap_ShouldFillGapAndSecondTimeReturnConflict() throws Exception {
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
    void createPlan_WhenNewPlanCreated_ModuleCanBeEnrolledThere() throws Exception {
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
    void getPlans_WhenNoPlans_ShouldReturnEmptyList() throws Exception {
        mockMvc.perform(get("/semesterplans"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void getPlans_ShouldNotReturnPlansOwnedByAnotherUser() throws Exception {
        SemesterPlan otherPlan = new SemesterPlan();
        otherPlan.setUser(otherUser);
        otherPlan.setSemester(winter);
        semesterplanRepository.save(otherPlan);

        mockMvc.perform(get("/semesterplans"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void getPlans_WhenPlansExist_ShouldReturnSortedPlansWithModules() throws Exception {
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
    void deletePlan_WhenLastPlanIsEmpty_ShouldReturnNoContentAndRemoveItFromGet() throws Exception {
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
    void deletePlan_WhenMiddlePlanIsEmpty_ShouldShowGapInGet() throws Exception {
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
    void deletePlan_WhenGapFilledViaPost_ShouldShowNoGapAnymore() throws Exception {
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
    void deletePlan_WhenMiddleRemovedAndPostWithoutBody_ShouldAppendAtEndAndKeepGap() throws Exception {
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
    void deletePlan_WhenPlanHasModules_ShouldReturnConflictAndKeepPlan() throws Exception {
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
    void deletePlan_WhenPlanUnknown_ShouldReturnNotFound() throws Exception {
        mockMvc.perform(delete("/semesterplans/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deletePlan_WhenPlanBelongsToOtherStudent_ShouldReturnNotFoundAndKeepPlan() throws Exception {
        SemesterPlan otherPlan = new SemesterPlan();
        otherPlan.setUser(otherUser);
        otherPlan.setSemester(winter);
        otherPlan = semesterplanRepository.save(otherPlan);

        mockMvc.perform(delete("/semesterplans/" + otherPlan.getId()))
                .andExpect(status().isNotFound());

        assertThat(semesterplanRepository.existsById(otherPlan.getId())).isTrue();
    }

    @Test
    void deletePlan_WhenIdIsNotANumber_ShouldReturnBadRequest() throws Exception {
        mockMvc.perform(delete("/semesterplans/abc"))
                .andExpect(status().isBadRequest());
    }

    // Review-Rueckmeldung: "gesperrt" soll den Plan komplett
    // unveraendert lassen, nicht nur Einplanen/Verschieben/Entfernen von Modulen betreffen.
    // Ein gesperrter, aber leerer Plan durfte vorher trotzdem per DELETE entfernt werden,
    // weil deleteSemesterPlan nur auf vorhandene Module geprueft hat, nicht auf isLocked().
    @Test
    void deletePlan_WhenPlanIsLocked_ShouldReturnConflictAndKeepPlan() throws Exception {
        SemesterPlan plan = createPlan(winter);
        plan.setLocked(true);
        semesterplanRepository.save(plan);

        mockMvc.perform(delete("/semesterplans/" + plan.getId()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", containsString("gesperrt")));

        assertThat(semesterplanRepository.existsById(plan.getId())).isTrue();
    }

    // ---------- Sperren/Entsperren: PUT /semesterplans/{id}/locked ----------

    @Test
    void setLocked_WhenPlanExists_ShouldLockPlanAndReturnIt() throws Exception {
        SemesterPlan plan = createPlan(winter);

        mockMvc.perform(put("/semesterplans/" + plan.getId() + "/locked")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"locked\": true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(plan.getId().intValue())))
                .andExpect(jsonPath("$.locked", is(true)));

        assertThat(semesterplanRepository.findById(plan.getId()).orElseThrow().isLocked()).isTrue();
    }

    @Test
    void setLocked_WhenPlanIsLocked_ShouldAllowUnlockingAgain() throws Exception {
        SemesterPlan plan = createPlan(winter);
        plan.setLocked(true);
        semesterplanRepository.save(plan);

        mockMvc.perform(put("/semesterplans/" + plan.getId() + "/locked")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"locked\": false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.locked", is(false)));

        assertThat(semesterplanRepository.findById(plan.getId()).orElseThrow().isLocked()).isFalse();
    }

    @Test
    void setLocked_WhenPlanUnknown_ShouldReturnNotFound() throws Exception {
        mockMvc.perform(put("/semesterplans/999999/locked")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"locked\": true}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void setLocked_WhenPlanBelongsToOtherStudent_ShouldReturnNotFoundAndKeepUnlocked() throws Exception {
        SemesterPlan otherPlan = new SemesterPlan();
        otherPlan.setUser(otherUser);
        otherPlan.setSemester(winter);
        otherPlan = semesterplanRepository.save(otherPlan);

        mockMvc.perform(put("/semesterplans/" + otherPlan.getId() + "/locked")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"locked\": true}"))
                .andExpect(status().isNotFound());

        assertThat(semesterplanRepository.findById(otherPlan.getId()).orElseThrow().isLocked()).isFalse();
    }

    @Test
    void setLocked_WhenLockedMissingInBody_ShouldReturnBadRequest() throws Exception {
        SemesterPlan plan = createPlan(winter);

        mockMvc.perform(put("/semesterplans/" + plan.getId() + "/locked")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void setLocked_WhenBodyMissing_ShouldReturnBadRequest() throws Exception {
        SemesterPlan plan = createPlan(winter);

        mockMvc.perform(put("/semesterplans/" + plan.getId() + "/locked")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getPlans_WhenPlanIsLocked_ShouldReturnLockedTrue() throws Exception {
        SemesterPlan plan = createPlan(winter);
        plan.setLocked(true);
        semesterplanRepository.save(plan);

        mockMvc.perform(get("/semesterplans"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].locked", is(true)));
    }

    @Test
    void getPlans_WhenGap_ShouldReturnLockedFalse() throws Exception {
        // KORRIGIERT: WiSe 2030/31 und SoSe 2031 folgen direkt aufeinander, es gibt also keine
        // Luecke dazwischen. Eine Luecke entsteht nur, wenn ein mittlerer Plan geloescht wird
        // (siehe deletePlan_WhenMiddlePlanIsEmpty_ShouldShowGapInGet) - gleiches Muster hier.
        createPlan(summer);
        SemesterPlan winterPlan = createPlan(winter);
        createPlan(semesterService.getOrCreate(Cycle.SOSE, 2031));

        mockMvc.perform(delete("/semesterplans/" + winterPlan.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/semesterplans"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[1].id", nullValue()))
                .andExpect(jsonPath("$[1].locked", is(false)));
    }

    // ---------- Alle sperren/entsperren: PUT /semesterplans/locked ----------

    private ResultActions putAllLocked(String body) throws Exception
    {
        return mockMvc.perform(put("/semesterplans/locked")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    // Ein Plan ist vorher gesperrt, einer nicht: Danach haben beide den gewuenschten Status
    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void setAllLocked_WhenPlansHaveDifferentStatus_ShouldSetAllAndReturnThem(boolean locked) throws Exception
    {
        SemesterPlan lockedPlan = createPlan(winter);
        lockedPlan.setLocked(true);
        semesterplanRepository.save(lockedPlan);
        createPlan(semestersAfter(winter, 1));

        putAllLocked("{\"locked\": " + locked + "}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].locked", contains(locked, locked)));

        assertThat(semesterplanRepository.findByUserIdOrderBySemesterStartDateAsc(testUser.getId()))
                .extracting(SemesterPlan::isLocked)
                .containsExactly(locked, locked);
    }

    @Test
    void setAllLocked_ShouldNotChangePlansOfOtherAccounts() throws Exception
    {
        createPlan(winter);
        SemesterPlan otherPlan = new SemesterPlan();
        otherPlan.setUser(otherUser);
        otherPlan.setSemester(winter);
        otherPlan = semesterplanRepository.save(otherPlan);

        putAllLocked("{\"locked\": true}").andExpect(status().isOk());

        assertThat(semesterplanRepository.findById(otherPlan.getId()).orElseThrow().isLocked()).isFalse();
    }

    @Test
    void setAllLocked_WhenNoPlansExist_ShouldReturnEmptyList() throws Exception
    {
        putAllLocked("{\"locked\": true}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"{}", "{\"locked\": null}", ""})
    void setAllLocked_WithInvalidBody_ShouldReturnBadRequestAndChangeNothing(String body) throws Exception
    {
        SemesterPlan plan = createPlan(winter);

        putAllLocked(body).andExpect(status().isBadRequest());

        assertThat(semesterplanRepository.findById(plan.getId()).orElseThrow().isLocked()).isFalse();
    }

    @Test
    void setLocked_WhenAllPlansWereLocked_ShouldUnlockOnlyThisPlan() throws Exception
    {
        SemesterPlan first = createPlan(winter);
        createPlan(semestersAfter(winter, 1));
        putAllLocked("{\"locked\": true}").andExpect(status().isOk());

        mockMvc.perform(put("/semesterplans/" + first.getId() + "/locked")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"locked\": false}"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/semesterplans"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].locked", contains(false, true)));
    }

    // ---------- Plan leeren: POST /semesterplans/clear-enrollments ----------

    @Test
    void clearEnrollments_WhenNoPlansExist_ShouldReturnZeroRemoved() throws Exception {
        mockMvc.perform(post("/semesterplans/clear-enrollments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.removedCount", is(0)));
    }

    @Test
    void clearEnrollments_WhenPlansAreEmpty_ShouldReturnZeroRemovedAndKeepPlans() throws Exception {
        createPlan(winter);
        createPlan(summer);

        mockMvc.perform(post("/semesterplans/clear-enrollments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.removedCount", is(0)));

        mockMvc.perform(get("/semesterplans"))
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void clearEnrollments_WhenUnlockedPlanHasModulesWithoutExamAttempts_ShouldRemoveThemAndKeepPlan() throws Exception {
        StudyModule moduleA = createModule("Modul A", "T-CLR1");
        StudyModule moduleB = createModule("Modul B", "T-CLR2");
        ModuleOffering offeringA = createOffering(moduleA, winter);
        ModuleOffering offeringB = createOffering(moduleB, winter);

        SemesterPlan plan = createPlan(winter);
        createEnrollment(plan, offeringA);
        createEnrollment(plan, offeringB);

        mockMvc.perform(post("/semesterplans/clear-enrollments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.removedCount", is(2)));

        assertThat(enrollmentRepository.findBySemesterPlanId(plan.getId())).isEmpty();
        assertThat(semesterplanRepository.existsById(plan.getId())).isTrue();
    }

    @Test
    void clearEnrollments_WhenEnrollmentHasExamAttempt_ShouldKeepIt() throws Exception {
        StudyModule moduleA = createModule("Modul mit Versuch", "T-CLR3");
        StudyModule moduleB = createModule("Modul ohne Versuch", "T-CLR4");
        ModuleOffering offeringA = createOffering(moduleA, winter);
        ModuleOffering offeringB = createOffering(moduleB, winter);

        SemesterPlan plan = createPlan(winter);
        Enrollment protectedEnrollment = createEnrollment(plan, offeringA);
        createExamAttempt(protectedEnrollment);
        createEnrollment(plan, offeringB);

        mockMvc.perform(post("/semesterplans/clear-enrollments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.removedCount", is(1)));

        assertThat(enrollmentRepository.findById(protectedEnrollment.getId())).isPresent();
        assertThat(enrollmentRepository.findBySemesterPlanId(plan.getId())).hasSize(1);
    }

    @Test
    void clearEnrollments_WhenPlanIsLocked_ShouldSkipItEntirely() throws Exception {
        StudyModule module = createModule("Modul im gesperrten Plan", "T-CLR5");
        ModuleOffering offering = createOffering(module, winter);

        SemesterPlan lockedPlan = createPlan(winter);
        lockedPlan.setLocked(true);
        semesterplanRepository.save(lockedPlan);
        createEnrollment(lockedPlan, offering);

        mockMvc.perform(post("/semesterplans/clear-enrollments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.removedCount", is(0)));

        assertThat(enrollmentRepository.findBySemesterPlanId(lockedPlan.getId())).hasSize(1);
    }

    // ---------- Kennzeichnen: PUT /semesterplans/{id}/semester-plan-type ----------

    private ResultActions putSemesterPlanType(Long semesterPlanId, String body) throws Exception {
        return mockMvc.perform(put("/semesterplans/" + semesterPlanId + "/semester-plan-type")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    private SemesterPlanType savedType(SemesterPlan plan) {
        return semesterplanRepository.findById(plan.getId()).orElseThrow().getSemesterPlanType();
    }

    @Test
    void createPlan_WhenNoTypeGiven_ShouldBeRegulaer() throws Exception {
        mockMvc.perform(post("/semesterplans"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.semesterPlanType", is("REGULAER")));

        mockMvc.perform(get("/semesterplans"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].semesterPlanType", is("REGULAER")));
    }

    @Test
    void getPlans_WhenGap_ShouldReturnTypeRegulaer() throws Exception {
        // Mittleres Semester (winter) bleibt ohne Plan und kommt als Luecke. Das Semester selbst gibt es (setUp).
        createPlan(summer);
        createPlan(semesterService.getOrCreate(Cycle.SOSE, 2031));

        mockMvc.perform(get("/semesterplans"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[1].id", nullValue()))
                .andExpect(jsonPath("$[1].semesterPlanType", is("REGULAER")));
    }

    @Test
    void setSemesterPlanType_WhenPlanIsEmpty_ShouldSaveTypeAndReturnPlan() throws Exception {
        SemesterPlan plan = createPlan(winter);

        putSemesterPlanType(plan.getId(), "{\"semesterPlanType\": \"URLAUB\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(plan.getId().intValue())))
                .andExpect(jsonPath("$.semesterPlanType", is("URLAUB")))
                .andExpect(jsonPath("$.modules", hasSize(0)));

        mockMvc.perform(get("/semesterplans"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].semesterPlanType", is("URLAUB")));
    }

    @Test
    void setSemesterPlanType_WhenAuslandAndPlanHasModules_ShouldReturnPlanWithModules() throws Exception {
        SemesterPlan plan = createPlan(winter);
        Enrollment withAttempt = createEnrollment(plan, createOffering(createModule("Modul mit Versuch", "T-TYP1"), winter));
        createExamAttempt(withAttempt);
        Enrollment withoutAttempt = createEnrollment(plan, createOffering(createModule("Modul ohne Versuch", "T-TYP2"), winter));

        putSemesterPlanType(plan.getId(), "{\"semesterPlanType\": \"AUSLAND\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.semesterPlanType", is("AUSLAND")))
                .andExpect(jsonPath("$.modules", hasSize(2)))
                .andExpect(jsonPath("$.modules[?(@.id == " + withAttempt.getId() + ")].hasExamAttempt", contains(true)))
                .andExpect(jsonPath("$.modules[?(@.id == " + withoutAttempt.getId() + ")].hasExamAttempt", contains(false)));

        assertThat(savedType(plan)).isEqualTo(SemesterPlanType.AUSLAND);
    }

    @Test
    void setSemesterPlanType_WhenUrlaubAndPlanHasModules_ShouldReturnConflictAndChangeNothing() throws Exception {
        SemesterPlan plan = createPlan(winter);
        createEnrollment(plan, createOffering(createModule("Modul im Plan", "T-TYP3"), winter));

        putSemesterPlanType(plan.getId(), "{\"semesterPlanType\": \"URLAUB\"}")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", containsString("enthaelt noch Module")));

        assertThat(savedType(plan)).isEqualTo(SemesterPlanType.REGULAER);
        assertThat(enrollmentRepository.findBySemesterPlanId(plan.getId())).hasSize(1);
    }

    @Test
    void setSemesterPlanType_WhenPlanIsLocked_ShouldReturnConflictAndKeepType() throws Exception {
        SemesterPlan plan = createPlan(winter);
        plan.setLocked(true);
        semesterplanRepository.save(plan);

        putSemesterPlanType(plan.getId(), "{\"semesterPlanType\": \"AUSLAND\"}")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", containsString("gesperrt")));

        assertThat(savedType(plan)).isEqualTo(SemesterPlanType.REGULAER);
    }

    @Test
    void setSemesterPlanType_WhenPlanUnknown_ShouldReturnNotFound() throws Exception {
        putSemesterPlanType(999999L, "{\"semesterPlanType\": \"URLAUB\"}")
                .andExpect(status().isNotFound());
    }

    @Test
    void setSemesterPlanType_WhenPlanBelongsToOtherStudent_ShouldReturnNotFoundAndKeepType() throws Exception {
        SemesterPlan otherPlan = new SemesterPlan();
        otherPlan.setUser(otherUser);
        otherPlan.setSemester(winter);
        otherPlan = semesterplanRepository.save(otherPlan);

        putSemesterPlanType(otherPlan.getId(), "{\"semesterPlanType\": \"URLAUB\"}")
                .andExpect(status().isNotFound());

        assertThat(savedType(otherPlan)).isEqualTo(SemesterPlanType.REGULAER);
    }

    @Test
    void setSemesterPlanType_WhenTypeMissingOrInvalid_ShouldReturnBadRequest() throws Exception {
        SemesterPlan plan = createPlan(winter);

        // Typ fehlt, Typ unbekannt, Body fehlt
        putSemesterPlanType(plan.getId(), "{}")
                .andExpect(status().isBadRequest());
        putSemesterPlanType(plan.getId(), "{\"semesterPlanType\": \"FERIEN\"}")
                .andExpect(status().isBadRequest());
        putSemesterPlanType(plan.getId(), "")
                .andExpect(status().isBadRequest());

        assertThat(savedType(plan)).isEqualTo(SemesterPlanType.REGULAER);
    }

    @Test
    void setSemesterPlanType_WithoutToken_ShouldReturnUnauthorized() throws Exception {
        SemesterPlan plan = createPlan(winter);
        // Eigenes MockMvc ohne Default-Token
        MockMvc anonymous = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(context.getBean(FilterChainProxy.class))
                .build();

        anonymous.perform(put("/semesterplans/" + plan.getId() + "/semester-plan-type")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"semesterPlanType\": \"URLAUB\"}"))
                .andExpect(status().isUnauthorized());

        assertThat(savedType(plan)).isEqualTo(SemesterPlanType.REGULAER);
    }

    @ParameterizedTest
    @EnumSource(Role.class)
    void createSemesterPlan_WithEveryRole_ShouldReturnCreated(Role role) throws Exception
    {
        User user = JwtTestSupport.createUser(userRepository, Set.of(role));
        MockMvc mockMvcWithRole = JwtTestSupport.mockMvcAsUser(context, jwtUtil, user.getId());

        mockMvcWithRole.perform(post("/semesterplans"))
                .andExpect(status().isCreated());
        mockMvcWithRole.perform(get("/semesterplans"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    // ---------- Startplaene: POST /semesterplans/start-plans ----------

    @Test
    void createStartPlans_WhenStartInCurrentSemester_ShouldCreate6ConsecutivePlans() throws Exception
    {
        Semester current = semesterService.getOrCreateCurrentSemester();
        createStudent(current);

        mockMvc.perform(post("/semesterplans/start-plans"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(6)))
                // Keine Luecken: jeder Eintrag ist ein echter Plan mit id
                .andExpect(jsonPath("$[*].id", everyItem(notNullValue())))
                .andExpect(jsonPath("$[0].semesterLabel", is(current.getSemesterLabel())))
                .andExpect(jsonPath("$[5].semesterLabel", is(semestersAfter(current, 5).getSemesterLabel())));
    }

    @Test
    void createStartPlans_WhenSemesterOfStudyIs8_ShouldCreate8PlansUpToCurrentSemester() throws Exception
    {
        // Start 7 Semester vor dem aktuellen -> heute im 8. Fachsemester
        Semester current = semesterService.getOrCreateCurrentSemester();
        Semester start = semestersBefore(current, 7);
        createStudent(start);

        mockMvc.perform(post("/semesterplans/start-plans"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(8)))
                .andExpect(jsonPath("$[0].semesterLabel", is(start.getSemesterLabel())))
                .andExpect(jsonPath("$[7].semesterLabel", is(current.getSemesterLabel())));
    }

    @Test
    void createStartPlans_WhenCalledTwice_ShouldNotCreateAnythingTwice() throws Exception
    {
        createStudent(semesterService.getOrCreateCurrentSemester());

        mockMvc.perform(post("/semesterplans/start-plans"))
                .andExpect(status().isOk());
        mockMvc.perform(post("/semesterplans/start-plans"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(6)));

        assertThat(semesterplanRepository.findByUserIdOrderBySemesterStartDateAsc(testUser.getId())).hasSize(6);
    }

    @Test
    void createStartPlans_WhenOnePlanExists_ShouldKeepItAndFillTheRest() throws Exception
    {
        // Wie die Test-Studentin in data.sql: schon ein Plan im zweiten Semester
        Semester current = semesterService.getOrCreateCurrentSemester();
        createStudent(current);
        SemesterPlan existing = createPlan(semestersAfter(current, 1));

        mockMvc.perform(post("/semesterplans/start-plans"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(6)))
                .andExpect(jsonPath("$[1].id", is(existing.getId().intValue())));
    }

    @Test
    void createStartPlans_WhenStartIsInThePast_ShouldAllowEnrollingInPastSemester() throws Exception
    {
        // Start vor zwei Semestern, das Modul passt zum Turnus des Startsemesters.
        // Bewusst kein Modulangebot anlegen: Das muss start-plans auch fuer vergangene Semester tun.
        Semester start = semestersBefore(semesterService.getOrCreateCurrentSemester(), 2);
        createStudent(start);
        StudyModule module = createModule("Programmierung 1", "B11");
        module.setCycle(start.getCycle());
        moduleRepository.save(module);

        mockMvc.perform(post("/semesterplans/start-plans"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].semesterLabel", is(start.getSemesterLabel())));

        // Ohne Modulangebot kaeme hier 409 "wird nicht angeboten"
        SemesterPlan pastPlan = semesterplanRepository
                .findByUserIdOrderBySemesterStartDateAsc(testUser.getId()).getFirst();
        mockMvc.perform(post("/semesterplans/" + pastPlan.getId() + "/enrollments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"moduleId\": " + module.getId() + "}"))
                .andExpect(status().isCreated());

        // Das Modul steht danach im Plan des vergangenen Semesters
        mockMvc.perform(get("/semesterplans"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id", is(pastPlan.getId().intValue())))
                .andExpect(jsonPath("$[0].modules", hasSize(1)));
    }

    @Test
    void createStartPlans_WhenAccountHasNoStudentProfile_ShouldReturnNotFound() throws Exception
    {
        // testUser hat ohne createStudent kein Studierendenprofil
        mockMvc.perform(post("/semesterplans/start-plans"))
                .andExpect(status().isNotFound());

        assertThat(semesterplanRepository.findByUserIdOrderBySemesterStartDateAsc(testUser.getId())).isEmpty();
    }

    @Test
    void createStartPlans_WithoutToken_ShouldReturnUnauthorized() throws Exception
    {
        MockMvc anonymous = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(context.getBean(FilterChainProxy.class))
                .build();

        anonymous.perform(post("/semesterplans/start-plans"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void createPlan_WhenNoBodyAndNoPlansAndStudentProfile_ShouldCreatePlanInStartSemester() throws Exception
    {
        // Mit Studierendenprofil beginnt "Semester hinzufuegen" am Startsemester, nicht am aktuellen
        Semester start = semestersBefore(semesterService.getOrCreateCurrentSemester(), 2);
        createStudent(start);

        mockMvc.perform(post("/semesterplans"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.semesterLabel", is(start.getSemesterLabel())));
    }

    // ---------- Nicht vor dem Studienbeginn: POST /semesterplans mit semesterId ----------

    @Test
    void createPlan_WhenSemesterIsBeforeStartSemester_ShouldReturnBadRequestAndCreateNothing() throws Exception
    {
        Semester current = semesterService.getOrCreateCurrentSemester();
        createStudent(current);
        Semester before = semestersBefore(current, 1);

        mockMvc.perform(post("/semesterplans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"semesterId\": " + before.getId() + "}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", is("Vor deinem Studienbeginn koennen keine Semester angelegt werden.")));

        assertThat(semesterplanRepository.findByUserIdOrderBySemesterStartDateAsc(testUser.getId())).isEmpty();
    }

    @Test
    void createPlan_WhenSemesterIsExactlyStartSemester_ShouldReturnCreated() throws Exception
    {
        // Grenzfall: das Startsemester selbst ist erlaubt
        Semester current = semesterService.getOrCreateCurrentSemester();
        createStudent(current);

        mockMvc.perform(post("/semesterplans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"semesterId\": " + current.getId() + "}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.semesterLabel", is(current.getSemesterLabel())));
    }

    @Test
    void createPlan_WhenAccountHasNoStudentProfile_ShouldAllowPastSemester() throws Exception
    {
        // Ohne Studierendenprofil gibt es kein Startsemester, also keine Pruefung
        Semester past = semesterService.getOrCreate(Cycle.SOSE, 2015);

        mockMvc.perform(post("/semesterplans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"semesterId\": " + past.getId() + "}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.semesterLabel", is("SoSe 2015")));
    }

    // ---------- Eigenes ECTS-Ziel: PUT /semesterplans/{id}/target-ects ----------

    private ResultActions putTargetEcts(Long semesterPlanId, String body) throws Exception
    {
        return mockMvc.perform(put("/semesterplans/" + semesterPlanId + "/target-ects")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    private void setGeneralTargetEcts(int targetEcts)
    {
        testUser.setTargetEcts(targetEcts);
        testUser = userRepository.saveAndFlush(testUser);
    }

    @Test
    void createPlan_WhenNoTargetGiven_ShouldUseGeneralTargetEcts() throws Exception
    {
        mockMvc.perform(post("/semesterplans"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.targetEcts", nullValue()))
                .andExpect(jsonPath("$.effectiveTargetEcts", is(30)));
    }

    @Test
    void getPlans_WhenGeneralTargetChanged_ShouldOnlyAffectPlansWithoutOwnTargetAndGaps() throws Exception
    {
        // WiSe 2030/31 mit eigenem Ziel, SoSe 2031 ist eine Luecke, WiSe 2031/32 ohne eigenes Ziel
        SemesterPlan ownTarget = createPlan(winter);
        semesterService.getOrCreateFollowingSemester(winter);
        createPlan(semestersAfter(winter, 2));
        putTargetEcts(ownTarget.getId(), "{\"targetEcts\": 10}").andExpect(status().isOk());

        setGeneralTargetEcts(25);

        mockMvc.perform(get("/semesterplans"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[*].effectiveTargetEcts", contains(10, 25, 25)))
                .andExpect(jsonPath("$[*].targetEcts", contains(is(10), nullValue(), nullValue())));
    }

    // 0 und 50 sind die Grenzen und noch erlaubt
    @ParameterizedTest
    @ValueSource(ints = {0, 22, 50})
    void setTargetEcts_WithValidValue_ShouldSaveAndReturnIt(int value) throws Exception
    {
        SemesterPlan plan = createPlan(winter);

        putTargetEcts(plan.getId(), "{\"targetEcts\": " + value + "}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.targetEcts", is(value)))
                .andExpect(jsonPath("$.effectiveTargetEcts", is(value)));

        mockMvc.perform(get("/semesterplans"))
                .andExpect(jsonPath("$[0].targetEcts", is(value)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"{\"targetEcts\": null}", "{}"})
    void setTargetEcts_WithNull_ShouldResetToGeneralTarget(String body) throws Exception
    {
        setGeneralTargetEcts(25);
        SemesterPlan plan = createPlan(winter);
        putTargetEcts(plan.getId(), "{\"targetEcts\": 10}").andExpect(status().isOk());

        putTargetEcts(plan.getId(), body)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.targetEcts", nullValue()))
                .andExpect(jsonPath("$.effectiveTargetEcts", is(25)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"{\"targetEcts\": -1}", "{\"targetEcts\": 51}", ""})
    void setTargetEcts_WithInvalidBody_ShouldReturnBadRequestAndKeepValue(String body) throws Exception
    {
        SemesterPlan plan = createPlan(winter);
        putTargetEcts(plan.getId(), "{\"targetEcts\": 10}").andExpect(status().isOk());

        putTargetEcts(plan.getId(), body).andExpect(status().isBadRequest());

        SemesterPlan saved = semesterplanRepository.findById(plan.getId()).orElseThrow();
        assertThat(saved.getTargetEcts()).isEqualTo(10);
    }

    @Test
    void setTargetEcts_WhenPlanIsLocked_ShouldStillSaveAndKeepLock() throws Exception
    {
        SemesterPlan plan = createPlan(winter);
        plan.setLocked(true);
        semesterplanRepository.save(plan);

        putTargetEcts(plan.getId(), "{\"targetEcts\": 10}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.targetEcts", is(10)))
                .andExpect(jsonPath("$.locked", is(true)));
    }

    @Test
    void setTargetEcts_WhenPlanBelongsToOtherAccount_ShouldReturnNotFoundAndKeepValue() throws Exception
    {
        SemesterPlan otherPlan = new SemesterPlan();
        otherPlan.setUser(otherUser);
        otherPlan.setSemester(winter);
        otherPlan = semesterplanRepository.save(otherPlan);

        putTargetEcts(otherPlan.getId(), "{\"targetEcts\": 10}").andExpect(status().isNotFound());

        assertThat(semesterplanRepository.findById(otherPlan.getId()).orElseThrow().getTargetEcts()).isNull();
    }

    // ---------- Ohne Anmeldung ----------

    @ParameterizedTest
    @ValueSource(strings = {"/semesterplans/locked", "/semesterplans/1/target-ects"})
    void putEndpoints_WithoutToken_ShouldReturnUnauthorized(String path) throws Exception
    {
        // Eigenes MockMvc ohne Token, das aus setUp schickt immer eins mit
        MockMvc withoutToken = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(context.getBean(FilterChainProxy.class))
                .build();

        withoutToken.perform(put(path)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());
    }

    // Studierendenprofil fuer testUser mit diesem Startsemester
    private void createStudent(Semester startSemester)
    {
        studentRepository.saveAndFlush(new Student(testUser, startSemester));
    }

    // Das Semester count Semester nach dem gegebenen
    private Semester semestersAfter(Semester semester, int count)
    {
        Semester result = semester;
        for (int i = 0; i < count; i++)
        {
            result = semesterService.getOrCreateFollowingSemester(result);
        }
        return result;
    }

    // Das Semester count Semester vor dem gegebenen: SoSe 2026 -> WiSe 2025/26 -> SoSe 2025
    private Semester semestersBefore(Semester semester, int count)
    {
        Semester result = semester;
        for (int i = 0; i < count; i++)
        {
            if (result.getCycle() == Cycle.SOSE)
            {
                result = semesterService.getOrCreate(Cycle.WISE, result.getYear() - 1);
            } else
            {
                result = semesterService.getOrCreate(Cycle.SOSE, result.getYear());
            }
        }
        return result;
    }
}
