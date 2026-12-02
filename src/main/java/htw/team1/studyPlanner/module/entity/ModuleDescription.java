package htw.team1.studyPlanner.module.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class ModuleDescription
{
    @Column(name = "learning_content", length = 2000)
    private String learningContent;

    @Column(name = "tools", length = 2000)
    private String tools;

    @Column(name = "practical_skills", length = 2000)
    private String practicalSkills;

    @Column(name = "methodological_competence", length = 2000)
    private String methodologicalCompetence;

    public ModuleDescription() {}

    public String getLearningContent() { return learningContent; }

    public String getTools() { return tools; }

    public String getPracticalSkills() { return practicalSkills; }

    public String getMethodologicalCompetence() { return methodologicalCompetence; }

    public void setLearningContent(String learningContent) { this.learningContent = learningContent; }

    public void setTools(String tools) { this.tools = tools; }

    public void setPracticalSkills(String practicalSkills) { this.practicalSkills = practicalSkills; }

    public void setMethodologicalCompetence(String methodologicalCompetence) { this.methodologicalCompetence = methodologicalCompetence; }
}
