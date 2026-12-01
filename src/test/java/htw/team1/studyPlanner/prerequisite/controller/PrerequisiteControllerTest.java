package htw.team1.studyPlanner.prerequisite.controller;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.web.servlet.MockMvc;

import htw.team1.studyPlanner.enums.Cycle;
import htw.team1.studyPlanner.enums.ModuleType;
import htw.team1.studyPlanner.enums.PrerequisiteMode;
import htw.team1.studyPlanner.module.entity.StudyModule;
import htw.team1.studyPlanner.module.repository.ModuleRepository;
import htw.team1.studyPlanner.prerequisite.entity.Prerequisite;
import htw.team1.studyPlanner.prerequisite.repository.PrerequisiteRepository;
import htw.team1.studyPlanner.security.JwtUtil;
import htw.team1.studyPlanner.support.JwtTestSupport;
import htw.team1.studyPlanner.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import tools.jackson.databind.json.JsonMapper;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class PrerequisiteControllerTest
{
 private MockMvc mockMvc;
 private final JsonMapper jsonMapper;
 private final ModuleRepository moduleRepository;
 private final PrerequisiteRepository prerequisiteRepository;
 private final UserRepository userRepository;
 private final JwtUtil jwtUtil;
 private final WebApplicationContext context;
	
	@Autowired
	private PrerequisiteControllerTest(
			MockMvc mockMvc,
			JsonMapper jsonMapper,
			ModuleRepository moduleRepository,
			PrerequisiteRepository prerequisiteRepository,
			UserRepository userRepository,
			JwtUtil jwtUtil,
			WebApplicationContext context
			) {
		this.mockMvc = mockMvc;
		this.jsonMapper = jsonMapper;
		this.moduleRepository = moduleRepository;
		this.prerequisiteRepository = prerequisiteRepository;
		this.userRepository = userRepository;
		this.jwtUtil = jwtUtil;
		this.context = context;
	}
	
	@BeforeEach
	void setUp() {
		var user = JwtTestSupport.createUser(userRepository);
		mockMvc = JwtTestSupport.mockMvcAsUser(context, jwtUtil, user.getId());
		prerequisiteRepository.deleteAllInBatch();
		moduleRepository.deleteAllInBatch();
        testm1 = moduleRepository.save(createModule("TestmodulEins", "B1", 1, 5, 4, ModuleType.PFLICHT, Cycle.WISE, "T1"));
        testm2 = moduleRepository.save(createModule("TestmodulZwei", "B2", 2, 6, 2, ModuleType.WAHLPFLICHT, null, "T2"));
        testm3 = moduleRepository.save(createModule("TestmodulDrei", "B3", 2, 6, 2, ModuleType.WAHLPFLICHT, Cycle.SOSE, "T3"));
        // B1 setzt B2 (empfohlen) und B3 (notwendig) voraus
        prerequisiteRepository.save(createPrerequisite(testm1, testm2, PrerequisiteMode.EMPFOHLEN));
        prerequisiteRepository.save(createPrerequisite(testm1, testm3, PrerequisiteMode.NOTWENDIG));
	}

	private StudyModule testm1;
	private StudyModule testm2;
	private StudyModule testm3;
	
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
	void getAllPredecessorsOfModuleByModuleNumber_withValidModuleNumberWithPredecessors_shouldReturnStatusOkAndList() throws Exception {
		mockMvc.perform(get("/predecessors/B1"))
		.andExpect(status().isOk())
		.andExpect(jsonPath("$", hasSize(2)))
		.andExpect(jsonPath("$[*].moduleNumber", containsInAnyOrder("B2", "B3")))
		.andExpect(jsonPath("$[?(@.moduleNumber == 'B2')].moduleId").value(testm2.getId().intValue()))
		.andExpect(jsonPath("$[?(@.moduleNumber == 'B2')].prerequisiteMode").value("EMPFOHLEN"))
		.andExpect(jsonPath("$[?(@.moduleNumber == 'B3')].prerequisiteMode").value("NOTWENDIG"));
	}

	@Test
	void savePrerequisite_withoutPredecessorModule_shouldBeRejected() {
		Prerequisite prerequisite = createPrerequisite(testm1, null, PrerequisiteMode.NOTWENDIG);
		assertThrows(DataIntegrityViolationException.class,
				() -> prerequisiteRepository.saveAndFlush(prerequisite));
	}

	@Test
	void getAllSuccessorsOfModuleByModuleNumber_withValidModuleNumberWithSuccessors_shouldReturnStatusOkAndList() throws Exception {
		mockMvc.perform(get("/successors/B2"))
		.andExpect(status().isOk())
		.andExpect(jsonPath("$", hasSize(1)))
		.andExpect(jsonPath("$[0].moduleNumber").value("B1"))
		.andExpect(jsonPath("$[0].moduleId").value(testm1.getId().intValue()))
		.andExpect(jsonPath("$[0].prerequisiteMode").value("EMPFOHLEN"));
	}
	
	@Test
	void getAllSuccessorsOfModuleByModuleNumber_withValidModuleNumberWithOutSuccessors_shouldReturnStatusOkAndEmptyList() throws Exception {
		mockMvc.perform(get("/successors/B1"))
		.andExpect(status().isOk())
		.andExpect(jsonPath("$", hasSize(0)));
	}

	@Test
	void getAllPredecessorsOfModuleByModuleNumber_withValidModuleNumberWithoutPredecessors_shouldReturnStatusOkAndEmptyList() throws Exception {
		mockMvc.perform(get("/predecessors/B2"))
		.andExpect(status().isOk())
		.andExpect(jsonPath("$", hasSize(0)));
	}

	@Test
	void getAllSuccessorsOfModuleByModuleNumber_withNoValidModuleNumber_shouldReturnNotFound() throws Exception {
		mockMvc.perform(get("/successors/B999"))
		.andExpect(status().isNotFound());
	}

	@Test
	void getAllPredecessorsOfModuleByModuleNumber_withNoValidModuleNumber_shouldReturnNotFound() throws Exception {
		mockMvc.perform(get("/predecessors/B999"))
		.andExpect(status().isNotFound());
	}
}
