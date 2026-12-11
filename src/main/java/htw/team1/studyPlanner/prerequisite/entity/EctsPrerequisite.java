package htw.team1.studyPlanner.prerequisite.entity;

import htw.team1.studyPlanner.enums.PrerequisiteMode;
import htw.team1.studyPlanner.module.entity.StudyModule;
import jakarta.persistence.*;

@Entity
@Table(name="module_ects_prerequisites", uniqueConstraints ={
        @UniqueConstraint(
                columnNames = {"fk_module_number", "prerequisite_mode"}
        )
})


public class EctsPrerequisite
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name="fk_module_number", referencedColumnName = "module_number", nullable = false)
    private StudyModule studyModule;

    @Column(name = "minimum_ects", nullable = false)
    private int minimumEcts;

    @Enumerated(EnumType.STRING)
    @Column(name="prerequisite_mode", nullable=false)
    private PrerequisiteMode prerequisiteMode;

    public EctsPrerequisite() {}

    public Long getId() { return id; }

    public StudyModule getStudyModule() { return studyModule; }

    public void setStudyModule(StudyModule studyModule) { this.studyModule = studyModule; }

    public int getMinimumEcts() { return minimumEcts; }

    public void setMinimumEcts(int minimumEcts){ this.minimumEcts = minimumEcts; }

    public PrerequisiteMode getPrerequisiteMode() { return prerequisiteMode; }

    public void setPrerequisiteMode(PrerequisiteMode prerequisiteMode) {this.prerequisiteMode = prerequisiteMode;}
}
