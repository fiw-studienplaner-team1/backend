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

    @Column(name = "practice", length = 2000)
    private String practice;

    @Column(name = "method_competence", length = 2000)
    private String methodCompetence;

    public ModuleDescription() {}

    public String getLearningContent() { return learningContent; }

    public String getTools() { return tools; }

    public String getPractice() { return practice; }

    public String getMethodCompetence() { return methodCompetence; }

    public void setLearningContent(String learningContent) { this.learningContent = learningContent; }

    public void setTools(String tools) { this.tools = tools; }

    public void setPractice(String practice) { this.practice = practice; }

    public void setMethodCompetence(String methodCompetence) { this.methodCompetence = methodCompetence; }
}
