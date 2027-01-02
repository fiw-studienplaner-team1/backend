package htw.team1.studyPlanner.prerequisite.controller;

import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import htw.team1.studyPlanner.enrollment.entity.Enrollment;
import htw.team1.studyPlanner.enrollment.repository.EnrollmentRepository;
import htw.team1.studyPlanner.enums.Cycle;
import htw.team1.studyPlanner.enums.ExamStatus;
import htw.team1.studyPlanner.enums.ModuleType;
import htw.team1.studyPlanner.enums.PrerequisiteMode;
import htw.team1.studyPlanner.examAttempt.entity.ExamAttempt;
import htw.team1.studyPlanner.examAttempt.repository.ExamAttemptRepository;
import htw.team1.studyPlanner.module.entity.StudyModule;
import htw.team1.studyPlanner.module.repository.ModuleRepository;
import htw.team1.studyPlanner.moduleoffering.entity.ModuleOffering;
import htw.team1.studyPlanner.moduleoffering.repository.ModuleOfferingRepository;
import htw.team1.studyPlanner.prerequisite.entity.EctsPrerequisite;
import htw.team1.studyPlanner.prerequisite.entity.Prerequisite;
import htw.team1.studyPlanner.prerequisite.repository.EctsPrerequisiteRepository;
import htw.team1.studyPlanner.prerequisite.repository.PrerequisiteRepository;
import htw.team1.studyPlanner.security.JwtUtil;
import htw.team1.studyPlanner.semester.entity.Semester;
import htw.team1.studyPlanner.semester.repository.SemesterRepository;
import htw.team1.studyPlanner.semesterplan.entity.SemesterPlan;
import htw.team1.studyPlanner.semesterplan.repository.SemesterPlanRepository;
import htw.team1.studyPlanner.support.JwtTestSupport;
import htw.team1.studyPlanner.user.entity.User;
import htw.team1.studyPlanner.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class PrerequisiteControllerTest
{
	private MockMvc mockMvc;
	private final ModuleRepository moduleRepository;
	private final PrerequisiteRepository prerequisiteRepository;
	private final EctsPrerequisiteRepository ectsPrerequisiteRepository;
	private final SemesterRepository semesterRepository;
	private final SemesterPlanRepository semesterPlanRepository;
	private final ModuleOfferingRepository moduleOfferingRepository;
	private final EnrollmentRepository enrollmentRepository;
	private final ExamAttemptRepository examAttemptRepository;
	private final UserRepository userRepository;
	private final JwtUtil jwtUtil;
	private final WebApplicationContext context;

	@Autowired
	private PrerequisiteControllerTest(
			MockMvc mockMvc,
			ModuleRepository moduleRepository,
			PrerequisiteRepository prerequisiteRepository,
			EctsPrerequisiteRepository ectsPrerequisiteRepository,
			SemesterRepository semesterRepository,
			SemesterPlanRepository semesterPlanRepository,
			ModuleOfferingRepository moduleOfferingRepository,
			EnrollmentRepository enrollmentRepository,
			ExamAttemptRepository examAttemptRepository,
			UserRepository userRepository,
			JwtUtil jwtUtil,
			WebApplicationContext context
	) {
		this.mockMvc = mockMvc;
		this.moduleRepository = moduleRepository;
		this.prerequisiteRepository = prerequisiteRepository;
		this.ectsPrerequisiteRepository = ectsPrerequisiteRepository;
		this.semesterRepository = semesterRepository;
		this.semesterPlanRepository = semesterPlanRepository;
		this.moduleOfferingRepository = moduleOfferingRepository;
		this.enrollmentRepository = enrollmentRepository;
		this.examAttemptRepository = examAttemptRepository;
		this.userRepository = userRepository;
		this.jwtUtil = jwtUtil;
		this.context = context;
	}

	private StudyModule testm1;
	private StudyModule testm2;
	private StudyModule testm3;

	private Semester wise25;
	private Semester sose26;
	private SemesterPlan planWise25;
	private SemesterPlan planSose26;
	private User student;

	@BeforeEach
	void setUp() {
		// In der Reihenfolge loeschen, in der die Tabellen aufeinander verweisen
		examAttemptRepository.deleteAllInBatch();
		enrollmentRepository.deleteAllInBatch();
		semesterPlanRepository.deleteAllInBatch();
		moduleOfferingRepository.deleteAllInBatch();
		ectsPrerequisiteRepository.deleteAllInBatch();
		prerequisiteRepository.deleteAllInBatch();
		moduleRepository.deleteAllInBatch();
		semesterRepository.deleteAllInBatch();

		// Eingeloggte Studentin: alle Requests laufen mit ihrem JWT
		student = JwtTestSupport.createUser(userRepository);
		mockMvc = JwtTestSupport.mockMvcAsUser(context, jwtUtil, student.getId());

		testm1 = moduleRepository.save(createModule("TestmodulEins", "B1", 1, 5, 4, ModuleType.PFLICHT, Cycle.WISE, "T1"));
		testm2 = moduleRepository.save(createModule("TestmodulZwei", "B2", 2, 6, 2, ModuleType.WAHLPFLICHT, null, "T2"));
		testm3 = moduleRepository.save(createModule("TestmodulDrei", "B3", 2, 6, 2, ModuleType.WAHLPFLICHT, Cycle.SOSE, "T3"));
		// B1 setzt B2 (empfohlen) und B3 (notwendig) voraus
		prerequisiteRepository.save(createPrerequisite(testm1, testm2, PrerequisiteMode.EMPFOHLEN));
		prerequisiteRepository.save(createPrerequisite(testm1, testm3, PrerequisiteMode.NOTWENDIG));

		// Zwei Semester mit je einem Plan der Studentin
		wise25 = semesterRepository.save(new Semester(Cycle.WISE, 2025, LocalDate.of(2025, 10, 1), LocalDate.of(2026, 3, 31)));
		sose26 = semesterRepository.save(new Semester(Cycle.SOSE, 2026, LocalDate.of(2026, 4, 1), LocalDate.of(2026, 9, 30)));
		planWise25 = semesterPlanRepository.save(createSemesterPlan(wise25));
		planSose26 = semesterPlanRepository.save(createSemesterPlan(sose26));
	}

	// --- Hilfsmethoden ---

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

	private Prerequisite createPrerequisite(StudyModule successorModule, StudyModule predecessorModule, PrerequisiteMode prerequisiteMode) {
		Prerequisite prerequisite = new Prerequisite();
		prerequisite.setSuccessorModule(successorModule);
		prerequisite.setPredecessorModule(predecessorModule);
		prerequisite.setPrerequisiteMode(prerequisiteMode);
		return prerequisite;
	}

	private SemesterPlan createSemesterPlan(Semester semester) {
		SemesterPlan plan = new SemesterPlan();
		plan.setUser(student);
		plan.setSemester(semester);
		return plan;
	}

	// Legt Modulangebot und Belegung fuer ein Modul in einem Plan an
	private Enrollment enroll(StudyModule module, SemesterPlan plan) {
		ModuleOffering offering = new ModuleOffering();
		offering.setModule(module);
		offering.setSemester(plan.getSemester());
		offering = moduleOfferingRepository.save(offering);

		Enrollment enrollment = new Enrollment();
		enrollment.setSemesterPlan(plan);
		enrollment.setModuleOffering(offering);
		return enrollmentRepository.save(enrollment);
	}

	private void passExam(Enrollment enrollment) {
		ExamAttempt attempt = new ExamAttempt();
		attempt.setEnrollment(enrollment);
		attempt.setAttemptNumber(1);
		attempt.setStatus(ExamStatus.BESTANDEN);
		examAttemptRepository.save(attempt);
	}

	private void ectsPrerequisite(StudyModule module, int minimumEcts, PrerequisiteMode mode) {
		EctsPrerequisite ectsPrerequisite = new EctsPrerequisite();
		ectsPrerequisite.setStudyModule(module);
		ectsPrerequisite.setMinimumEcts(minimumEcts);
		ectsPrerequisite.setPrerequisiteMode(mode);
		ectsPrerequisiteRepository.save(ectsPrerequisite);
	}

	// --- GET /prerequisites (Graph) ---

	@Test
	void getAllPrerequisites_withValidData_shouldReturnStatusOk() throws Exception {
		mockMvc.perform(get("/prerequisites"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(2)));
	}

	@Test
	void getAllPrerequisites_withValidData_shouldMapPredecessorAndSuccessorCorrectly() throws Exception {
		mockMvc.perform(get("/prerequisites"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].id", everyItem(notNullValue())))
				.andExpect(jsonPath("$[?(@.predecessorModuleNumber == 'B2')].predecessorModuleId").value(testm2.getId().intValue()))
				.andExpect(jsonPath("$[?(@.predecessorModuleNumber == 'B2')].successorModuleNumber").value("B1"))
				.andExpect(jsonPath("$[?(@.predecessorModuleNumber == 'B2')].successorModuleId").value(testm1.getId().intValue()))
				.andExpect(jsonPath("$[?(@.predecessorModuleNumber == 'B2')].prerequisiteMode").value("EMPFOHLEN"))
				.andExpect(jsonPath("$[?(@.predecessorModuleNumber == 'B3')].prerequisiteMode").value("NOTWENDIG"));
	}

	@Test
	void savePrerequisite_withoutPredecessorModule_shouldBeRejected() {
		Prerequisite prerequisite = createPrerequisite(testm1, null, PrerequisiteMode.NOTWENDIG);
		assertThrows(DataIntegrityViolationException.class,
				() -> prerequisiteRepository.saveAndFlush(prerequisite));
	}

	// --- GET /prerequisites/{moduleId}?semesterPlanId=... (Pruefung) ---

	@Test
	void getAllPrerequisitesOfModule_withNothingEnrolled_shouldReturnAllAsOpenAndNotFulfilled() throws Exception {
		mockMvc.perform(get("/prerequisites/" + testm1.getId()).param("semesterPlanId", planSose26.getId().toString()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.moduleNumber").value("B1"))
				.andExpect(jsonPath("$.modulePrerequisites", hasSize(2)))
				.andExpect(jsonPath("$.modulePrerequisites[*].enrollmentStatus", everyItem(org.hamcrest.Matchers.is("OFFEN"))))
				.andExpect(jsonPath("$.modulePrerequisites[*].fulfilled", everyItem(org.hamcrest.Matchers.is(false))))
				.andExpect(jsonPath("$.ectsPrerequisites", hasSize(0)));
	}

	@Test
	void getAllPrerequisitesOfModule_withPredecessorEnrolledEarlier_shouldReturnFulfilled() throws Exception {
		enroll(testm3, planWise25);

		mockMvc.perform(get("/prerequisites/" + testm1.getId()).param("semesterPlanId", planSose26.getId().toString()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.modulePrerequisites[?(@.moduleNumber == 'B3')].moduleName").value("TestmodulDrei"))
				.andExpect(jsonPath("$.modulePrerequisites[?(@.moduleNumber == 'B3')].enrollmentStatus").value("BELEGT"))
				.andExpect(jsonPath("$.modulePrerequisites[?(@.moduleNumber == 'B3')].fulfilled").value(true))
				.andExpect(jsonPath("$.modulePrerequisites[?(@.moduleNumber == 'B2')].enrollmentStatus").value("OFFEN"))
				.andExpect(jsonPath("$.modulePrerequisites[?(@.moduleNumber == 'B2')].fulfilled").value(false));
	}

	@Test
	void getAllPrerequisitesOfModule_withPredecessorInSameSemester_shouldReturnNotFulfilled() throws Exception {
		enroll(testm3, planSose26);

		mockMvc.perform(get("/prerequisites/" + testm1.getId()).param("semesterPlanId", planSose26.getId().toString()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.modulePrerequisites[?(@.moduleNumber == 'B3')].fulfilled").value(false));
	}

	@Test
	void getAllPrerequisitesOfModule_withPassedExam_shouldReturnStatusBestanden() throws Exception {
		Enrollment enrollment = enroll(testm3, planWise25);
		passExam(enrollment);

		mockMvc.perform(get("/prerequisites/" + testm1.getId()).param("semesterPlanId", planSose26.getId().toString()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.modulePrerequisites[?(@.moduleNumber == 'B3')].enrollmentStatus").value("BESTANDEN"))
				.andExpect(jsonPath("$.modulePrerequisites[?(@.moduleNumber == 'B3')].fulfilled").value(true));
	}

	@Test
	void getAllPrerequisitesOfModule_withEctsPrerequisite_shouldReturnAchievedEcts() throws Exception {
		ectsPrerequisite(testm1, 6, PrerequisiteMode.NOTWENDIG);
		enroll(testm3, planWise25);   // 6 ECTS im Semester davor

		mockMvc.perform(get("/prerequisites/" + testm1.getId()).param("semesterPlanId", planSose26.getId().toString()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.ectsPrerequisites", hasSize(1)))
				.andExpect(jsonPath("$.ectsPrerequisites[0].minimumEcts").value(6))
				.andExpect(jsonPath("$.ectsPrerequisites[0].achievedEcts").value(6))
				.andExpect(jsonPath("$.ectsPrerequisites[0].fulfilled").value(true));
	}

	@Test
	void getAllPrerequisitesOfModule_withNoValidModuleId_shouldReturnNotFound() throws Exception {
		mockMvc.perform(get("/prerequisites/999999").param("semesterPlanId", planSose26.getId().toString()))
				.andExpect(status().isNotFound());
	}

	@Test
	void getAllPrerequisitesOfModule_withNoValidSemesterPlanId_shouldReturnNotFound() throws Exception {
		mockMvc.perform(get("/prerequisites/" + testm1.getId()).param("semesterPlanId", "999999"))
				.andExpect(status().isNotFound());
	}

	@Test
	void getAllPrerequisitesOfModule_withSemesterPlanOfOtherStudent_shouldReturnNotFound() throws Exception {
		User otherStudent = JwtTestSupport.createUser(userRepository);
		SemesterPlan otherPlan = new SemesterPlan();
		otherPlan.setUser(otherStudent);
		otherPlan.setSemester(sose26);
		otherPlan = semesterPlanRepository.save(otherPlan);

		mockMvc.perform(get("/prerequisites/" + testm1.getId()).param("semesterPlanId", otherPlan.getId().toString()))
				.andExpect(status().isNotFound());
	}

	// --- POST /prerequisites/check ---

	private ResultActions postCheck(String changes) throws Exception {
		return mockMvc.perform(post("/prerequisites/check")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"changes\": [" + changes + "]}"));
	}

	@Test
	void checkPlannedChanges_withPredecessorRemoved_shouldReturnNewlyBrokenAndSaveNothing() throws Exception {
		Enrollment predecessor = enroll(testm3, planWise25);
		Enrollment successor = enroll(testm1, planSose26);

		postCheck("{\"enrollmentId\": " + predecessor.getId() + "}")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].enrollmentId").value(successor.getId()))
				.andExpect(jsonPath("$[0].modulePrerequisites[?(@.moduleNumber == 'B3')].newlyBroken").value(true))
				.andExpect(jsonPath("$[0].modulePrerequisites[?(@.moduleNumber == 'B2')].newlyBroken").value(false));

		assertTrue(enrollmentRepository.existsById(predecessor.getId()));
	}

	@Test
	void checkPlannedChanges_withMoveAndNewModule_shouldSaveNothing() throws Exception {
		Enrollment predecessor = enroll(testm3, planWise25);

		postCheck("{\"enrollmentId\": " + predecessor.getId() + ", \"targetSemesterPlanId\": " + planSose26.getId() + "},"
				+ "{\"moduleId\": " + testm1.getId() + ", \"targetSemesterPlanId\": " + planSose26.getId() + "}")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(2)))
				.andExpect(jsonPath("$[0].moduleNumber").value("B1"))
				.andExpect(jsonPath("$[0].enrollmentId").value(nullValue()))
				.andExpect(jsonPath("$[0].modulePrerequisites[?(@.moduleNumber == 'B3')].semesterLabel").value("SoSe 2026"));

		assertEquals(1, enrollmentRepository.count());
		assertTrue(enrollmentRepository.findByIdAndSemesterPlanId(predecessor.getId(), planWise25.getId()).isPresent());
	}

	@Test
	void checkPlannedChanges_withPassedExam_shouldCountButNotCheckEnrollment() throws Exception {
		passExam(enroll(testm3, planWise25));
		enroll(testm1, planSose26);

		postCheck("")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].modulePrerequisites[?(@.moduleNumber == 'B3')].fulfilled").value(true));
	}

	@Test
	void checkPlannedChanges_withPlanOrEnrollmentOfOtherStudent_shouldReturnNotFound() throws Exception {
		SemesterPlan otherPlan = new SemesterPlan();
		otherPlan.setUser(JwtTestSupport.createUser(userRepository));
		otherPlan.setSemester(sose26);
		otherPlan = semesterPlanRepository.save(otherPlan);
		Enrollment otherEnrollment = enroll(testm3, otherPlan);

		postCheck("{\"enrollmentId\": " + otherEnrollment.getId() + "}").andExpect(status().isNotFound());
		postCheck("{\"moduleId\": " + testm1.getId() + ", \"targetSemesterPlanId\": " + otherPlan.getId() + "}")
				.andExpect(status().isNotFound());
	}

	@Test
	void checkPlannedChanges_withInvalidBody_shouldReturnBadRequest() throws Exception {
		postCheck("{}").andExpect(status().isBadRequest());
		mockMvc.perform(post("/prerequisites/check")).andExpect(status().isBadRequest());
	}
}
