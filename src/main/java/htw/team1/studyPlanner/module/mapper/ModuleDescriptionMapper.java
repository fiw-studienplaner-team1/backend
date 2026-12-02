package htw.team1.studyPlanner.module.mapper;

import htw.team1.studyPlanner.module.dto.ModuleDescriptionDTO;
import htw.team1.studyPlanner.module.entity.ModuleDescription;

import java.util.Arrays;
import java.util.List;

public final class ModuleDescriptionMapper
{
    private ModuleDescriptionMapper() {}

    // Entity -> DTO: Texte aus der DB an den Zeilenumbruechen in Stichpunkt-Listen zerlegen.
    // Hibernate liefert null, wenn alle vier Spalten leer sind -> dann vier leere Listen.
    public static ModuleDescriptionDTO toDTO(ModuleDescription description)
    {
        if (description == null)
        {
            return new ModuleDescriptionDTO(List.of(), List.of(), List.of(), List.of());
        }

        return new ModuleDescriptionDTO(
                splitLines(description.getLearningContent()),
                splitLines(description.getTools()),
                splitLines(description.getPracticalSkills()),
                splitLines(description.getMethodologicalCompetence())
        );
    }

    // DTO -> Entity: Stichpunkt-Listen mit Zeilenumbruechen zu einem Text zusammenfuegen.
    public static ModuleDescription toEntity(ModuleDescriptionDTO dto)
    {
        if (dto == null)
        {
            return null;
        }

        ModuleDescription description = new ModuleDescription();
        description.setLearningContent(joinLines(dto.learningContent()));
        description.setTools(joinLines(dto.tools()));
        description.setPracticalSkills(joinLines(dto.practicalSkills()));
        description.setMethodologicalCompetence(joinLines(dto.methodologicalCompetence()));
        return description;
    }

    private static List<String> splitLines(String text)
    {
        if (text == null || text.isBlank())
        {
            return List.of();
        }

        return Arrays.stream(text.split("\n"))
                .map(String::trim)
                .filter(line -> !line.isEmpty())
                .toList();
    }

    private static String joinLines(List<String> lines)
    {
        if (lines == null || lines.isEmpty())
        {
            return null;
        }

        return String.join("\n", lines);
    }
}