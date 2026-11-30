package htw.team1.studyPlanner.prerequisite.entity;

import htw.team1.studyPlanner.module.entity.StudyModule;
import htw.team1.studyPlanner.enums.PrerequisiteMode;
import jakarta.persistence.*;

//TODO erweitern um nicht-Modul-Vorraussetzungen
@Entity
@Table(name="module_prerequisites", uniqueConstraints={
	    @UniqueConstraint(
	    		columnNames = {"fk_successor_module_number", "fk_predecessor_module_number"}
	    		)
	    })
public class Prerequisite
{
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long id;
	
	// hier nicht id von StudyModule, da generierte Ids keine garantierte
	// Verbindung zum konkreten Modul haben
	@ManyToOne
    @JoinColumn(name="fk_successor_module_number", referencedColumnName="module_number", nullable=false)
	private StudyModule successorModule;

	// TODO nullable=false lockern, wenn nicht-Modul-Voraussetzungen dazukommen;
	// dann muessen auch die Mapper im PrerequisiteService und die DTOs null behandeln
	@ManyToOne
	@JoinColumn(name="fk_predecessor_module_number", referencedColumnName="module_number", nullable=false)
	private StudyModule predecessorModule;
	
	@Enumerated(EnumType.STRING)
	@Column(name="prerequisite_mode", nullable=false)
	private PrerequisiteMode prerequisiteMode;
	
	public Prerequisite() {}

	public Long getId()
	{
		return this.id;
	}

	public StudyModule getSuccessorModule()
	{
		return this.successorModule;
	}

	public void setSuccessorModule(StudyModule successorModule)
	{
		this.successorModule = successorModule;
	}

	public StudyModule getPredecessorModule()
	{
		return this.predecessorModule;
	}

	public void setPredecessorModule(StudyModule predecessorModule)
	{
		this.predecessorModule = predecessorModule;
	}

	public PrerequisiteMode getPrerequisiteMode()
	{
		return this.prerequisiteMode;
	}

	public void setPrerequisiteMode(PrerequisiteMode prerequisiteMode)
	{
		this.prerequisiteMode = prerequisiteMode;
	}
	
}
