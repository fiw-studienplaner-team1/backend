
package htw.team1.studyPlanner.examAttempt.controller;

import htw.team1.studyPlanner.enrollment.entity.Enrollment;
import htw.team1.studyPlanner.enrollment.repository.EnrollmentRepository;
import htw.team1.studyPlanner.enums.Cycle;
import htw.team1.studyPlanner.enums.ExamStatus;
import htw.team1.studyPlanner.examAttempt.entity.ExamAttempt;
import htw.team1.studyPlanner.examAttempt.repository.ExamAttemptRepository;
import htw.team1.studyPlanner.module.entity.StudyModule;
import htw.team1.studyPlanner.module.repository.ModuleRepository;
import htw.team1.studyPlanner.moduleoffering.entity.ModuleOffering;
import htw.team1.studyPlanner.moduleoffering.repository.ModuleOfferingRepository;
import htw.team1.studyPlanner.semester.entity.Semester;
import htw.team1.studyPlanner.semester.service.SemesterService;
import htw.team1.studyPlanner.semesterplan.entity.SemesterPlan;
import htw.team1.studyPlanner.semesterplan.repository.SemesterPlanRepository;
import htw.team1.studyPlanner.security.JwtUtil;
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
import com.jayway.jsonpath.JsonPath;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ExamAttemptControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ExamAttemptRepository examAttemptRepository;
    @Autowired
    private EnrollmentRepository enrollmentRepository;
    @Autowired
    private SemesterPlanRepository semesterPlanRepository;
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

    // Eingeloggte Test-Userin: alle Anfragen in diesem Test laufen mit ihrem Token
    private User testUser;
    private Semester summer;

    @BeforeEach
    void setUp() {
        cleanUp();
        testUser = JwtTestSupport.createUser(userRepository);
        mockMvc = JwtTestSupport.mockMvcAsUser(context, jwtUtil, testUser.getId());
        summer = semesterService.getOrCreate(Cycle.SOSE, 2030);
    }

    @AfterEach
    void tearDown() {
        cleanUp();
    }

    // Reihenfolge wichtig: erst Kinder-Tabellen löschen, dann Eltern-Tabellen
    private void cleanUp() {
        examAttemptRepository.deleteAll();
        enrollmentRepository.deleteAll();
        semesterPlanRepository.deleteAll();
        moduleOfferingRepository.deleteAll();
        moduleRepository.deleteAll();
    }

    private Enrollment createEnrollmentForUser(User user, String moduleNumber, boolean gradable) {
        StudyModule module = new StudyModule();
        module.setName("Testmodul " + moduleNumber);
        module.setModuleNumber(moduleNumber);
        module.setShortName(moduleNumber);
        module.setEcts(5);
        module.setWeeklyHours(4);
        module.setCycle(Cycle.SOSE);
        module.setGradable(gradable);
        moduleRepository.save(module);

        ModuleOffering offering = new ModuleOffering();
        offering.setModule(module);
        offering.setSemester(summer);
        moduleOfferingRepository.save(offering);

        SemesterPlan plan = new SemesterPlan();
        plan.setUser(user);
        plan.setSemester(summer);
        semesterPlanRepository.save(plan);

        Enrollment enrollment = new Enrollment();
        enrollment.setSemesterPlan(plan);
        enrollment.setModuleOffering(offering);
        return enrollmentRepository.save(enrollment);
    }

    // ---------- Laden: GET /exam-attempts & GET /enrollments/{id}/exam-attempts ----------

    @Test
    void getAllExamAttempts_WhenNoneExist_ShouldReturnEmptyList() throws Exception {
        mockMvc.perform(get("/exam-attempts/by-module"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void getGrades_ShouldReturnAllOfficialGrades() throws Exception {
        mockMvc.perform(get("/grades"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(11)))
                .andExpect(jsonPath("$[0]", is(1.0)))
                .andExpect(jsonPath("$[10]", is(5.0)));
    }

    // ---------- Anlegen: POST /enrollments/{enrollmentId}/exam-attempts ----------

    @Test
    void createExamAttempt_WhenValidPassedAttempt_ShouldReturnCreatedAndUpdateStatus() throws Exception {
        Enrollment enrollment = createEnrollmentForUser(testUser, "T-102", true);

        mockMvc.perform(post("/semesterplans/" + enrollment.getSemesterPlan().getId() + "/enrollments/" + enrollment.getId() + "/exam-attempts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"grade\": 2.3, \"passed\": true}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.attemptNumber", is(1)))
                .andExpect(jsonPath("$.grade", is(2.3)))
                .andExpect(jsonPath("$.status", is("BESTANDEN")));

        // Prüfen, ob Modul-Gesamtstatus auf BESTANDEN steht
        mockMvc.perform(get("/exam-attempts/by-module"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].usedAttempts", is(1)))
                .andExpect(jsonPath("$[0].remainingAttempts", is(3)))
                .andExpect(jsonPath("$[0].moduleExamStatus", is("BESTANDEN")));
    }

    @Test
    void createExamAttempt_WhenAlreadyPassed_ShouldReturnConflict() throws Exception {
        Enrollment enrollment = createEnrollmentForUser(testUser, "T-103", true);

        mockMvc.perform(post("/semesterplans/" + enrollment.getSemesterPlan().getId() + "/enrollments/" + enrollment.getId() + "/exam-attempts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"grade\": 1.7, \"passed\": true}"))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/semesterplans/" + enrollment.getSemesterPlan().getId() + "/enrollments/" + enrollment.getId() + "/exam-attempts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"grade\": 2.0, \"passed\": true}"))
                .andExpect(status().isConflict());
    }

    @Test
    void createExamAttempt_WhenGradeGivenForUngradableModule_ShouldReturnBadRequest() throws Exception {
        Enrollment enrollment = createEnrollmentForUser(testUser, "T-104", false);

        mockMvc.perform(post("/semesterplans/" + enrollment.getSemesterPlan().getId() + "/enrollments/" + enrollment.getId() + "/exam-attempts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"grade\": 2.0, \"passed\": true}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createExamAttempt_WhenEnrollmentBelongsToOtherStudent_ShouldReturnNotFound() throws Exception {
        Enrollment otherEnrollment = createEnrollmentForUser(JwtTestSupport.createUser(userRepository), "T-105", true);

        mockMvc.perform(post("/semesterplans/" + otherEnrollment.getSemesterPlan().getId() + "/enrollments/" + otherEnrollment.getId() + "/exam-attempts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"grade\": 2.0, \"passed\": true}"))
                .andExpect(status().isNotFound());
    }

    // ---------- Aktualisieren: PUT /exam-attempts/{id} ----------

    @Test
    void createExamAttempt_WithoutResult_ShouldReturnBadRequest() throws Exception {
        Enrollment enrollment = createEnrollmentForUser(testUser, "T-108", true);

        mockMvc.perform(post("/semesterplans/" + enrollment.getSemesterPlan().getId()
                        + "/enrollments/" + enrollment.getId() + "/exam-attempts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createExamAttempt_UngradedWithoutPassed_ShouldReturnBadRequest() throws Exception {
        Enrollment enrollment = createEnrollmentForUser(testUser, "T-109", false);

        mockMvc.perform(post("/semesterplans/" + enrollment.getSemesterPlan().getId()
                        + "/enrollments/" + enrollment.getId() + "/exam-attempts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createExamAttempt_WhenInvalidGradeStep_ShouldReturnBadRequest() throws Exception {
        Enrollment enrollment = createEnrollmentForUser(testUser, "T-110", true);

        mockMvc.perform(post("/semesterplans/" + enrollment.getSemesterPlan().getId()
                        + "/enrollments/" + enrollment.getId() + "/exam-attempts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"grade\": 1.5, \"passed\": true}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateExamAttempt_WhenValid_ShouldUpdateGradeAndStatus() throws Exception {
        Enrollment enrollment = createEnrollmentForUser(testUser, "T-106", true);

        MvcResult created = mockMvc.perform(post("/semesterplans/" + enrollment.getSemesterPlan().getId() + "/enrollments/" + enrollment.getId() + "/exam-attempts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"grade\": 5.0, \"passed\": false}"))
                .andExpect(status().isCreated())
                .andReturn();

        Integer attemptId = JsonPath.read(created.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(put("/exam-attempts/" + attemptId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"grade\": 2.7, \"passed\": true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.grade", is(2.7)))
                .andExpect(jsonPath("$.status", is("BESTANDEN")));
    }

    // ---------- Löschen: DELETE /exam-attempts/{id} ----------

    @Test
    void deleteExamAttempt_WhenFirstOfTwoDeleted_ShouldRenumberRemainingToOne() throws Exception {
        Enrollment enrollment = createEnrollmentForUser(testUser, "T-107", true);

        MvcResult first = mockMvc.perform(post("/semesterplans/" + enrollment.getSemesterPlan().getId() + "/enrollments/" + enrollment.getId() + "/exam-attempts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"grade\": 5.0, \"passed\": false}"))
                .andExpect(status().isCreated())
                .andReturn();
        Integer firstId = JsonPath.read(first.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(post("/semesterplans/" + enrollment.getSemesterPlan().getId() + "/enrollments/" + enrollment.getId() + "/exam-attempts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"grade\": 5.0, \"passed\": false}"))
                .andExpect(status().isCreated());

        mockMvc.perform(delete("/exam-attempts/" + firstId))
                .andExpect(status().isNoContent());

        // Verbleibender Versuch muss jetzt attemptNumber = 1 haben
        mockMvc.perform(get("/exam-attempts/by-module"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].usedAttempts", is(1)))
                .andExpect(jsonPath("$[0].examAttempts", hasSize(1)))
                .andExpect(jsonPath("$[0].examAttempts[0].attemptNumber", is(1)));
    }

    @Test
    void createExamAttempt_AcrossTwoEnrollmentsOfSameModule_ShouldLimitToFourAndGroupByModule() throws Exception {
        Enrollment firstEnrollment = createEnrollmentForUser(testUser, "T-200", true);
        StudyModule sharedModule = firstEnrollment.getModuleOffering().getModule();

        Semester winter = semesterService.getOrCreate(Cycle.WISE, 2030);
        ModuleOffering secondOffering = new ModuleOffering();
        secondOffering.setModule(sharedModule);
        secondOffering.setSemester(winter);
        moduleOfferingRepository.save(secondOffering);

        SemesterPlan secondPlan = new SemesterPlan();
        secondPlan.setUser(testUser);
        secondPlan.setSemester(winter);
        semesterPlanRepository.save(secondPlan);

        Enrollment secondEnrollment = new Enrollment();
        secondEnrollment.setSemesterPlan(secondPlan);
        secondEnrollment.setModuleOffering(secondOffering);
        enrollmentRepository.save(secondEnrollment);

        String urlPlan1 = "/semesterplans/" + firstEnrollment.getSemesterPlan().getId()
                + "/enrollments/" + firstEnrollment.getId() + "/exam-attempts";
        String urlPlan2 = "/semesterplans/" + secondPlan.getId()
                + "/enrollments/" + secondEnrollment.getId() + "/exam-attempts";

        mockMvc.perform(post(urlPlan1).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"grade\": 5.0, \"passed\": false}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.attemptNumber", is(1)));
        mockMvc.perform(post(urlPlan1).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"grade\": 5.0, \"passed\": false}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.attemptNumber", is(2)));

        mockMvc.perform(post(urlPlan2).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"grade\": 5.0, \"passed\": false}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.attemptNumber", is(3)));
        mockMvc.perform(post(urlPlan2).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"grade\": 5.0, \"passed\": false}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.attemptNumber", is(4)));

        mockMvc.perform(post(urlPlan2).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"grade\": 5.0, \"passed\": false}"))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/exam-attempts/by-module"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].moduleNumber", is("T-200")))
                .andExpect(jsonPath("$[0].usedAttempts", is(4)))
                .andExpect(jsonPath("$[0].remainingAttempts", is(0)))
                .andExpect(jsonPath("$[0].moduleExamStatus", is("ENDGUELTIG_NICHT_BESTANDEN")))
                .andExpect(jsonPath("$[0].examAttempts", hasSize(4)));
    }

    @Test
    void deleteEnrollment_WhenExamAttemptsExist_ShouldReturnConflict() throws Exception {
        Enrollment enrollment = createEnrollmentForUser(testUser, "T-201", true);
        Long planId = enrollment.getSemesterPlan().getId();
        Long enrollmentId = enrollment.getId();

        mockMvc.perform(post("/semesterplans/" + planId + "/enrollments/" + enrollmentId + "/exam-attempts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"grade\": 5.0, \"passed\": false}"))
                .andExpect(status().isCreated());

        mockMvc.perform(delete("/semesterplans/" + planId + "/enrollments/" + enrollmentId))
                .andExpect(status().isConflict());
    }

    @Test
    void updateExamAttempt_WhenEarlierAttemptSetToPassedWhileLaterExists_ShouldReturnBadRequest() throws Exception {
        Enrollment enrollment = createEnrollmentForUser(testUser, "T-202", true);
        String url = "/semesterplans/" + enrollment.getSemesterPlan().getId()
                + "/enrollments/" + enrollment.getId() + "/exam-attempts";

        MvcResult first = mockMvc.perform(post(url)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"grade\": 5.0, \"passed\": false}"))
                .andExpect(status().isCreated())
                .andReturn();
        Integer firstId = JsonPath.read(first.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(post(url)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"grade\": 5.0, \"passed\": false}"))
                .andExpect(status().isCreated());

        mockMvc.perform(put("/exam-attempts/" + firstId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"grade\": 2.0, \"passed\": true}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", notNullValue()));
    }

    @Test
    void updateExamAttempt_AcrossTwoEnrollmentsWhenEarlierSetToPassed_ShouldReturnBadRequest() throws Exception {
        Enrollment firstEnrollment = createEnrollmentForUser(testUser, "T-203", true);
        StudyModule sharedModule = firstEnrollment.getModuleOffering().getModule();

        Semester winter = semesterService.getOrCreate(Cycle.WISE, 2030);
        ModuleOffering secondOffering = new ModuleOffering();
        secondOffering.setModule(sharedModule);
        secondOffering.setSemester(winter);
        moduleOfferingRepository.save(secondOffering);

        SemesterPlan secondPlan = new SemesterPlan();
        secondPlan.setUser(testUser);
        secondPlan.setSemester(winter);
        semesterPlanRepository.save(secondPlan);

        Enrollment secondEnrollment = new Enrollment();
        secondEnrollment.setSemesterPlan(secondPlan);
        secondEnrollment.setModuleOffering(secondOffering);
        enrollmentRepository.save(secondEnrollment);

        String urlPlan1 = "/semesterplans/" + firstEnrollment.getSemesterPlan().getId()
                + "/enrollments/" + firstEnrollment.getId() + "/exam-attempts";
        String urlPlan2 = "/semesterplans/" + secondPlan.getId()
                + "/enrollments/" + secondEnrollment.getId() + "/exam-attempts";

        MvcResult first = mockMvc.perform(post(urlPlan1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"grade\": 5.0, \"passed\": false}"))
                .andExpect(status().isCreated())
                .andReturn();
        Integer firstId = JsonPath.read(first.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(post(urlPlan2)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"grade\": 5.0, \"passed\": false}"))
                .andExpect(status().isCreated());

        mockMvc.perform(put("/exam-attempts/" + firstId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"grade\": 2.0, \"passed\": true}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", notNullValue()));
    }

    @Test
    void moveEnrollment_WhenExamAttemptsExist_ShouldReturnConflict() throws Exception {
        Enrollment enrollment = createEnrollmentForUser(testUser, "T-205", true);
        String attemptUrl = "/semesterplans/" + enrollment.getSemesterPlan().getId()
                + "/enrollments/" + enrollment.getId() + "/exam-attempts";

        mockMvc.perform(post(attemptUrl)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"grade\": 5.0, \"passed\": false}"))
                .andExpect(status().isCreated());

        Semester targetSemester = semesterService.getOrCreate(Cycle.WISE, 2031);
        SemesterPlan targetPlan = new SemesterPlan();
        targetPlan.setUser(testUser);
        targetPlan.setSemester(targetSemester);
        semesterPlanRepository.save(targetPlan);

        // Falls euer Endpoint @PatchMapping nutzt, hier patch(...) statt put(...) verwenden:
        mockMvc.perform(put("/semesterplans/" + enrollment.getSemesterPlan().getId()
                        + "/enrollments/" + enrollment.getId() + "/move")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"targetSemesterPlanId\": " + targetPlan.getId() + "}"))
                .andExpect(status().isConflict());
    }

    @Test
    void getExamAttempts_CriticalFlagAndModuleExamStatus_ShouldReflectAttemptHistory() throws Exception {
        Enrollment enrollment = createEnrollmentForUser(testUser, "T-301", true);
        String postUrl = "/semesterplans/" + enrollment.getSemesterPlan().getId()
                + "/enrollments/" + enrollment.getId() + "/exam-attempts";

        // 2 nicht bestandene Versuche -> critical = false
        for (int i = 0; i < 2; i++) {
            mockMvc.perform(post(postUrl)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"grade\": 5.0, \"passed\": false}"))
                    .andExpect(status().isCreated());
        }
        mockMvc.perform(get("/exam-attempts/by-module"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].critical").value(false));

        // 3. nicht bestandener Versuch -> remainingAttempts = 1, critical = true
        mockMvc.perform(post(postUrl)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"grade\": 5.0, \"passed\": false}"))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/exam-attempts/by-module"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].remainingAttempts").value(1))
                .andExpect(jsonPath("$[0].critical").value(true));

        // 4. Versuch bestanden -> critical = false, moduleExamStatus = BESTANDEN
        mockMvc.perform(post(postUrl)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"grade\": 2.0, \"passed\": true}"))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/exam-attempts/by-module"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].critical").value(false))
                .andExpect(jsonPath("$[0].moduleExamStatus").value("BESTANDEN"));
    }

    @Test
    void getExamAttempts_AfterFourFailedAttempts_ShouldHaveStatusEndgueltigNichtBestanden() throws Exception {
        Enrollment enrollment = createEnrollmentForUser(testUser, "T-302", true);
        String postUrl = "/semesterplans/" + enrollment.getSemesterPlan().getId()
                + "/enrollments/" + enrollment.getId() + "/exam-attempts";

        for (int i = 0; i < 4; i++) {
            mockMvc.perform(post(postUrl)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"grade\": 5.0, \"passed\": false}"))
                    .andExpect(status().isCreated());
        }

        mockMvc.perform(get("/exam-attempts/by-module"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].moduleExamStatus").value("ENDGUELTIG_NICHT_BESTANDEN"))
                .andExpect(jsonPath("$[0].remainingAttempts").value(0));
    }

    @Test
    void createExamAttempt_UngradableModule_ShouldDeriveStatusFromPassedFlag() throws Exception {
        Enrollment enrollment = createEnrollmentForUser(testUser, "T-303", false);
        String postUrl = "/semesterplans/" + enrollment.getSemesterPlan().getId()
                + "/enrollments/" + enrollment.getId() + "/exam-attempts";

        mockMvc.perform(post(postUrl)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"passed\": false}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("NICHT_BESTANDEN"));

        mockMvc.perform(post(postUrl)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"passed\": true}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("BESTANDEN"));
    }

    @Test
    void createExamAttempt_WhenGradeAndPassedContradict_ShouldReturnBadRequest() throws Exception {
        Enrollment enrollment = createEnrollmentForUser(testUser, "T-304", true);
        String postUrl = "/semesterplans/" + enrollment.getSemesterPlan().getId()
                + "/enrollments/" + enrollment.getId() + "/exam-attempts";

        mockMvc.perform(post(postUrl)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"grade\": 5.0, \"passed\": true}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getExamAttempts_WithMultipleModulesIncludingPassed_ShouldReturnAllModules() throws Exception {
        Enrollment passedEnrollment = createEnrollmentForUser(testUser, "T-305", true);
        Enrollment tempEnrollment = createEnrollmentForUser(JwtTestSupport.createUser(userRepository), "T-306", true);

        ModuleOffering secondOffering = tempEnrollment.getModuleOffering();
        enrollmentRepository.delete(tempEnrollment);
        semesterPlanRepository.delete(tempEnrollment.getSemesterPlan());

        Enrollment failedEnrollment = new Enrollment();
        failedEnrollment.setSemesterPlan(passedEnrollment.getSemesterPlan());
        failedEnrollment.setModuleOffering(secondOffering);
        failedEnrollment = enrollmentRepository.save(failedEnrollment);

        mockMvc.perform(post("/semesterplans/" + passedEnrollment.getSemesterPlan().getId()
                        + "/enrollments/" + passedEnrollment.getId() + "/exam-attempts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"grade\": 1.7, \"passed\": true}"))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/semesterplans/" + failedEnrollment.getSemesterPlan().getId()
                        + "/enrollments/" + failedEnrollment.getId() + "/exam-attempts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"grade\": 5.0, \"passed\": false}"))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/exam-attempts/by-module"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void deleteExamAttempt_MiddleOfThree_ShouldRenumberRemainingToOneAndTwo() throws Exception {
        Enrollment enrollment = createEnrollmentForUser(testUser, "T-307", true);
        String postUrl = "/semesterplans/" + enrollment.getSemesterPlan().getId()
                + "/enrollments/" + enrollment.getId() + "/exam-attempts";

        mockMvc.perform(post(postUrl)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"grade\": 5.0, \"passed\": false}"))
                .andExpect(status().isCreated());

        MvcResult second = mockMvc.perform(post(postUrl)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"grade\": 5.0, \"passed\": false}"))
                .andExpect(status().isCreated())
                .andReturn();
        Integer secondId = JsonPath.read(second.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(post(postUrl)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"grade\": 5.0, \"passed\": false}"))
                .andExpect(status().isCreated());

        mockMvc.perform(delete("/exam-attempts/" + secondId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/exam-attempts/by-module"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].examAttempts", hasSize(2)))
                .andExpect(jsonPath("$[0].examAttempts[0].attemptNumber").value(1))
                .andExpect(jsonPath("$[0].examAttempts[1].attemptNumber").value(2));
    }

    @Test
    void updateAndDeleteExamAttempt_ForForeignStudent_ShouldReturnNotFound() throws Exception {
        Enrollment foreignEnrollment = createEnrollmentForUser(JwtTestSupport.createUser(userRepository), "T-308", true);
        ExamAttempt foreignAttempt = new ExamAttempt();
        foreignAttempt.setEnrollment(foreignEnrollment);
        foreignAttempt.setAttemptNumber(1);
        foreignAttempt.setGrade(new BigDecimal("5.0"));
        foreignAttempt.setStatus(ExamStatus.NICHT_BESTANDEN);
        foreignAttempt = examAttemptRepository.save(foreignAttempt);

        mockMvc.perform(put("/exam-attempts/" + foreignAttempt.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"grade\": 2.0, \"passed\": true}"))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/exam-attempts/" + foreignAttempt.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void getExamAttemptsByModule_ShouldNotIncludeAttemptsOfOtherUsers() throws Exception {
        Enrollment foreignEnrollment = createEnrollmentForUser(JwtTestSupport.createUser(userRepository), "T-312", true);
        ExamAttempt foreignAttempt = new ExamAttempt();
        foreignAttempt.setEnrollment(foreignEnrollment);
        foreignAttempt.setAttemptNumber(1);
        foreignAttempt.setGrade(new BigDecimal("5.0"));
        foreignAttempt.setStatus(ExamStatus.NICHT_BESTANDEN);
        examAttemptRepository.save(foreignAttempt);

        // testUser hat selbst keine Versuche und sieht die der anderen Userin nicht
        mockMvc.perform(get("/exam-attempts/by-module"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void getExamAttemptsByModule_WhenUngradedModuleHasFailedAttempt_ShouldReturnNullRemainingAttempts() throws Exception {
        Enrollment enrollment = createEnrollmentForUser(testUser, "T-309", false);
        String postUrl = "/semesterplans/" + enrollment.getSemesterPlan().getId()
                + "/enrollments/" + enrollment.getId() + "/exam-attempts";

        mockMvc.perform(post(postUrl)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"passed\": false}"))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/exam-attempts/by-module"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].gradable", is(false)))
                .andExpect(jsonPath("$[0].remainingAttempts", is(nullValue())))
                .andExpect(jsonPath("$[0].critical", is(false)))
                .andExpect(jsonPath("$[0].moduleExamStatus", is("NOCH_NICHT_BESTANDEN")));
    }

    @Test
    void createExamAttempt_UngradableModule_ShouldNotLimitAttemptsToFour() throws Exception {
        Enrollment enrollment = createEnrollmentForUser(testUser, "T-313", false);
        String postUrl = "/semesterplans/" + enrollment.getSemesterPlan().getId()
                + "/enrollments/" + enrollment.getId() + "/exam-attempts";

        // Unbenotete Module haben keine Obergrenze: auch ein 5. Versuch wird angelegt
        for (int i = 1; i <= 5; i++) {
            mockMvc.perform(post(postUrl)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"passed\": false}"))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.attemptNumber", is(i)));
        }

        mockMvc.perform(get("/exam-attempts/by-module"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].usedAttempts", is(5)))
                .andExpect(jsonPath("$[0].remainingAttempts", is(nullValue())))
                .andExpect(jsonPath("$[0].moduleExamStatus", is("NOCH_NICHT_BESTANDEN")));
    }

    @Test
    void createExamAttempt_WhenEarlierSemesterAddedLater_ShouldRenumberChronologically() throws Exception {
        Enrollment soSeEnrollment = createEnrollmentForUser(testUser, "T-310", true);
        StudyModule sharedModule = soSeEnrollment.getModuleOffering().getModule();

        Semester winter = semesterService.getOrCreate(Cycle.WISE, 2030);
        ModuleOffering wiSeOffering = new ModuleOffering();
        wiSeOffering.setModule(sharedModule);
        wiSeOffering.setSemester(winter);
        moduleOfferingRepository.save(wiSeOffering);

        SemesterPlan wiSePlan = new SemesterPlan();
        wiSePlan.setUser(testUser);
        wiSePlan.setSemester(winter);
        semesterPlanRepository.save(wiSePlan);

        Enrollment wiSeEnrollment = new Enrollment();
        wiSeEnrollment.setSemesterPlan(wiSePlan);
        wiSeEnrollment.setModuleOffering(wiSeOffering);
        enrollmentRepository.save(wiSeEnrollment);

        String wiSeUrl = "/semesterplans/" + wiSePlan.getId()
                + "/enrollments/" + wiSeEnrollment.getId() + "/exam-attempts";
        String soSeUrl = "/semesterplans/" + soSeEnrollment.getSemesterPlan().getId()
                + "/enrollments/" + soSeEnrollment.getId() + "/exam-attempts";

        // 1. Zuerst Versuch im spaeteren WiSe 2030 eintragen -> wird zunaechst Versuch #1
        MvcResult wiSeResult = mockMvc.perform(post(wiSeUrl)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"grade\": 5.0, \"passed\": false}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.attemptNumber", is(1)))
                .andReturn();
        Integer wiSeAttemptId = JsonPath.read(wiSeResult.getResponse().getContentAsString(), "$.id");

        // 2. Danach Versuch im frueheren SoSe 2030 nachtragen -> bekommt Versuch #1, WiSe wird #2
        MvcResult soSeResult = mockMvc.perform(post(soSeUrl)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"grade\": 5.0, \"passed\": false}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.attemptNumber", is(1)))
                .andReturn();
        Integer soSeAttemptId = JsonPath.read(soSeResult.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(get("/exam-attempts/by-module"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].examAttempts", hasSize(2)))
                .andExpect(jsonPath("$[0].examAttempts[0].id", is(soSeAttemptId)))
                .andExpect(jsonPath("$[0].examAttempts[0].attemptNumber", is(1)))
                .andExpect(jsonPath("$[0].examAttempts[1].id", is(wiSeAttemptId)))
                .andExpect(jsonPath("$[0].examAttempts[1].attemptNumber", is(2)));
    }

    @Test
    void createExamAttempt_WhenPassedAttemptAddedInEarlierSemesterBeforeLaterAttempt_ShouldReturnBadRequest() throws Exception {
        Enrollment soSeEnrollment = createEnrollmentForUser(testUser, "T-311", true);
        StudyModule sharedModule = soSeEnrollment.getModuleOffering().getModule();

        Semester winter = semesterService.getOrCreate(Cycle.WISE, 2030);
        ModuleOffering wiSeOffering = new ModuleOffering();
        wiSeOffering.setModule(sharedModule);
        wiSeOffering.setSemester(winter);
        moduleOfferingRepository.save(wiSeOffering);

        SemesterPlan wiSePlan = new SemesterPlan();
        wiSePlan.setUser(testUser);
        wiSePlan.setSemester(winter);
        semesterPlanRepository.save(wiSePlan);

        Enrollment wiSeEnrollment = new Enrollment();
        wiSeEnrollment.setSemesterPlan(wiSePlan);
        wiSeEnrollment.setModuleOffering(wiSeOffering);
        enrollmentRepository.save(wiSeEnrollment);

        String wiSeUrl = "/semesterplans/" + wiSePlan.getId()
                + "/enrollments/" + wiSeEnrollment.getId() + "/exam-attempts";
        String soSeUrl = "/semesterplans/" + soSeEnrollment.getSemesterPlan().getId()
                + "/enrollments/" + soSeEnrollment.getId() + "/exam-attempts";

        // 1. Zuerst nicht bestandenen Versuch im WiSe 2030 eintragen
        mockMvc.perform(post(wiSeUrl)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"grade\": 5.0, \"passed\": false}"))
                .andExpect(status().isCreated());

        // 2. Danach bestandenen Versuch im frueheren SoSe 2030 nachtragen -> 400 Bad Request
        mockMvc.perform(post(soSeUrl)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"grade\": 2.0, \"passed\": true}"))
                .andExpect(status().isBadRequest());
    }
}
 
 
 