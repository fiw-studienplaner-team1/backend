package htw.team1.studyPlanner.module.dto;

import java.util.List;

public record ModuleDescriptionDTO(
        List<String> learningContent,
        List<String> tools,
        List<String> practicalSkills,
        List<String> methodologicalCompetence
) {}