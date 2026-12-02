package htw.team1.studyPlanner.module.mapper;

import htw.team1.studyPlanner.module.dto.ModuleDescriptionDTO;
import htw.team1.studyPlanner.module.entity.ModuleDescription;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModuleDescriptionMapperTest {

    @Test
    void toDTO_WhenDescriptionIsNull_ShouldReturnEmptyLists() {
        ModuleDescriptionDTO dto = ModuleDescriptionMapper.toDTO(null);

        assertTrue(dto.learningContent().isEmpty());
        assertTrue(dto.tools().isEmpty());
        assertTrue(dto.practicalSkills().isEmpty());
        assertTrue(dto.methodologicalCompetence().isEmpty());
    }

    @Test
    void toDTO_WhenTextHasLineBreaks_ShouldSplitIntoList() {
        ModuleDescription description = new ModuleDescription();
        description.setLearningContent("Variablen\nSchleifen\nObjektorientierung");

        ModuleDescriptionDTO dto = ModuleDescriptionMapper.toDTO(description);

        assertEquals(List.of("Variablen", "Schleifen", "Objektorientierung"), dto.learningContent());
    }

    @Test
    void toDTO_WhenTextHasSpacesAndEmptyLines_ShouldTrimAndSkipEmptyLines() {
        ModuleDescription description = new ModuleDescription();
        description.setTools("  Java  \n\n   \nIDE");

        ModuleDescriptionDTO dto = ModuleDescriptionMapper.toDTO(description);

        assertEquals(List.of("Java", "IDE"), dto.tools());
    }

    @Test
    void toDTO_WhenSingleFieldIsNullOrBlank_ShouldReturnEmptyListForThatField() {
        ModuleDescription description = new ModuleDescription();
        description.setLearningContent("Variablen");
        description.setTools(null);
        description.setPracticalSkills("   ");

        ModuleDescriptionDTO dto = ModuleDescriptionMapper.toDTO(description);

        assertEquals(List.of("Variablen"), dto.learningContent());
        assertTrue(dto.tools().isEmpty());
        assertTrue(dto.practicalSkills().isEmpty());
        assertTrue(dto.methodologicalCompetence().isEmpty());
    }

    @Test
    void toEntity_WhenDtoIsNull_ShouldReturnNull() {
        assertNull(ModuleDescriptionMapper.toEntity(null));
    }

    @Test
    void toEntity_WhenListsAreFilled_ShouldJoinWithLineBreaks() {
        ModuleDescriptionDTO dto = new ModuleDescriptionDTO(
                List.of("Variablen", "Schleifen"),
                List.of("Java"),
                List.of(),
                null
        );

        ModuleDescription description = ModuleDescriptionMapper.toEntity(dto);

        assertEquals("Variablen\nSchleifen", description.getLearningContent());
        assertEquals("Java", description.getTools());
        assertNull(description.getPracticalSkills());
        assertNull(description.getMethodologicalCompetence());
    }

    @Test
    void toEntityAndBack_ShouldKeepSameLists() {
        ModuleDescriptionDTO original = new ModuleDescriptionDTO(
                List.of("Variablen", "Schleifen"),
                List.of("Java", "IDE"),
                List.of("Programme schreiben"),
                List.of("Debugging")
        );

        ModuleDescriptionDTO result = ModuleDescriptionMapper.toDTO(ModuleDescriptionMapper.toEntity(original));

        assertEquals(original, result);
    }
}