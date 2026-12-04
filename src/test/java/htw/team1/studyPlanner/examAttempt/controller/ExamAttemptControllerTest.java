
package htw.team1.studyPlanner.examAttempt.controller;

import htw.team1.studyPlanner.enrollment.entity.Enrollment;
import htw.team1.studyPlanner.enrollment.repository.EnrollmentRepository;
import htw.team1.studyPlanner.enums.Cycle;
import htw.team1.studyPlanner.examattempt.repository.ExamAttemptRepository;
import htw.team1.studyPlanner.module.entity.StudyModule;
import htw.team1.studyPlanner.module.repository.ModuleRepository;
import htw.team1.studyPlanner.moduleoffering.entity.ModuleOffering;
import htw.team1.studyPlanner.moduleoffering.repository.ModuleOfferingRepository;
import htw.team1.studyPlanner.semester.entity.Semester;
import htw.team1.studyPlanner.semester.service.SemesterService;
import htw.team1.studyPlanner.semesterplan.entity.SemesterPlan;
import htw.team1.studyPlanner.semesterplan.repository.SemesterPlanRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import com.jayway.jsonpath.JsonPath;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

    @SpringBootTest
    @AutoConfigureMockMvc
    class ExamAttemptControllerTest {

        private static final Long TEST_STUDENT_ID = 1L;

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

        private Semester summer;

        @BeforeEach
        void setUp() {
            cleanUp();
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

        private Enrollment createEnrollmentForStudent(Long userId, String moduleNumber, boolean gradable) {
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
            plan.setUserId(userId);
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
            mockMvc.perform(get("/exam-attempts"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(0)));
        }

        @Test
        void getExamAttemptsForEnrollment_WhenEmpty_ShouldReturnModuleWithZeroAttempts() throws Exception {
            Enrollment enrollment = createEnrollmentForStudent(TEST_STUDENT_ID, "T-101", true);

            mockMvc.perform(get("/enrollments/" + enrollment.getId() + "/exam-attempts"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.enrollmentId", is(enrollment.getId().intValue())))
                    .andExpect(jsonPath("$.moduleNumber", is("T-101")))
                    .andExpect(jsonPath("$.gradable", is(true)))
                    .andExpect(jsonPath("$.usedAttempts", is(0)))
                    .andExpect(jsonPath("$.remainingAttempts", is(4)))
                    .andExpect(jsonPath("$.moduleExamStatus", is("OFFEN")))
                    .andExpect(jsonPath("$.critical", is(false)))
                    .andExpect(jsonPath("$.examAttempts", hasSize(0)));
        }

        // ---------- Anlegen: POST /enrollments/{enrollmentId}/exam-attempts ----------

        @Test
        void createExamAttempt_WhenValidPassedAttempt_ShouldReturnCreatedAndUpdateStatus() throws Exception {
            Enrollment enrollment = createEnrollmentForStudent(TEST_STUDENT_ID, "T-102", true);

            mockMvc.perform(post("/enrollments/" + enrollment.getId() + "/exam-attempts")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"attemptNumber\": 1, \"grade\": 2.3, \"passed\": true}"))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id", notNullValue()))
                    .andExpect(jsonPath("$.attemptNumber", is(1)))
                    .andExpect(jsonPath("$.grade", is(2.3)))
                    .andExpect(jsonPath("$.status", is("BESTANDEN")));

            // Prüfen, ob Modul-Gesamtstatus auf BESTANDEN steht
            mockMvc.perform(get("/enrollments/" + enrollment.getId() + "/exam-attempts"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.usedAttempts", is(1)))
                    .andExpect(jsonPath("$.remainingAttempts", is(3)))
                    .andExpect(jsonPath("$.moduleExamStatus", is("BESTANDEN")));
        }

        @Test
        void createExamAttempt_WhenAlreadyPassed_ShouldReturnConflict() throws Exception {
            Enrollment enrollment = createEnrollmentForStudent(TEST_STUDENT_ID, "T-103", true);

            mockMvc.perform(post("/enrollments/" + enrollment.getId() + "/exam-attempts")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"attemptNumber\": 1, \"grade\": 1.7, \"passed\": true}"))
                    .andExpect(status().isCreated());

            mockMvc.perform(post("/enrollments/" + enrollment.getId() + "/exam-attempts")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"attemptNumber\": 2, \"grade\": 2.0, \"passed\": true}"))
                    .andExpect(status().isConflict());
        }

        @Test
        void createExamAttempt_WhenGradeGivenForUngradableModule_ShouldReturnBadRequest() throws Exception {
            Enrollment enrollment = createEnrollmentForStudent(TEST_STUDENT_ID, "T-104", false);

            mockMvc.perform(post("/enrollments/" + enrollment.getId() + "/exam-attempts")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"attemptNumber\": 1, \"grade\": 2.0, \"passed\": true}"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        void createExamAttempt_WhenEnrollmentBelongsToOtherStudent_ShouldReturnNotFound() throws Exception {
            Enrollment otherEnrollment = createEnrollmentForStudent(2L, "T-105", true);

            mockMvc.perform(post("/enrollments/" + otherEnrollment.getId() + "/exam-attempts")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"attemptNumber\": 1, \"grade\": 2.0, \"passed\": true}"))
                    .andExpect(status().isNotFound());
        }

        // ---------- Aktualisieren: PUT /exam-attempts/{id} ----------

        @Test
        void updateExamAttempt_WhenValid_ShouldUpdateGradeAndStatus() throws Exception {
            Enrollment enrollment = createEnrollmentForStudent(TEST_STUDENT_ID, "T-106", true);

            MvcResult created = mockMvc.perform(post("/enrollments/" + enrollment.getId() + "/exam-attempts")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"attemptNumber\": 1, \"grade\": 5.0, \"passed\": false}"))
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
            Enrollment enrollment = createEnrollmentForStudent(TEST_STUDENT_ID, "T-107", true);

            MvcResult first = mockMvc.perform(post("/enrollments/" + enrollment.getId() + "/exam-attempts")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"attemptNumber\": 1, \"grade\": 5.0, \"passed\": false}"))
                    .andExpect(status().isCreated())
                    .andReturn();
            Integer firstId = JsonPath.read(first.getResponse().getContentAsString(), "$.id");

            mockMvc.perform(post("/enrollments/" + enrollment.getId() + "/exam-attempts")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"attemptNumber\": 2, \"grade\": 5.0, \"passed\": false}"))
                    .andExpect(status().isCreated());

            mockMvc.perform(delete("/exam-attempts/" + firstId))
                    .andExpect(status().isNoContent());

            // Verbleibender Versuch muss jetzt attemptNumber = 1 haben
            mockMvc.perform(get("/enrollments/" + enrollment.getId() + "/exam-attempts"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.usedAttempts", is(1)))
                    .andExpect(jsonPath("$.examAttempts", hasSize(1)))
                    .andExpect(jsonPath("$.examAttempts[0].attemptNumber", is(1)));
        }
    }


