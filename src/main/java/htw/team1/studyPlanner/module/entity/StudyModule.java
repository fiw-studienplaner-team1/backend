package htw.team1.studyPlanner.module.entity;

import htw.team1.studyPlanner.enums.Cycle;
import htw.team1.studyPlanner.enums.ModuleForm;
import htw.team1.studyPlanner.enums.ModuleType;
import jakarta.persistence.*;

@Entity
@Table(name="modules")
public class StudyModule
{
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private Long id;

	@Column(name = "name", nullable = false)
	private String name;

	@Column(name = "module_number", nullable = false, unique = true)
	private String moduleNumber;

	@Column(name = "recommended_semester")
	private Integer recommendedSemester;

    @Column(name = "gradable", nullable = false)
    private boolean gradable;

	@Column(name = "ects", nullable = false)
	private Integer ects;

	@Column(name = "weekly_hours", nullable = false)
	private Integer weeklyHours;

	@Enumerated(EnumType.STRING)
	@Column(name = "module_type")
	private ModuleType moduleType;

	@Enumerated(EnumType.STRING)
	@Column(name = "cycle")
	private Cycle cycle;

	@Enumerated(EnumType.STRING)
	@Column(name = "module_form")
	private ModuleForm moduleForm;

    @Column(name = "short_name", nullable = false)
    private String shortName;

    // TODO Performance: moduleDescription liegt in derselben Tabelle und wird deshalb bei jedem
    // findAll()/findById() mitgeladen, auch fuer GET /modules und GET /modules/{id}, die die
    // Beschreibung gar nicht ausliefern. Aktuell unkritisch (wenige Module, max. 2000 Zeichen je Spalte).
    // Falls das zum Problem wird: DTO-Projection ohne die Embedded-Spalten fuer diese Endpunkte einfuehren.
    @Embedded
    private ModuleDescription moduleDescription;

	public StudyModule() {}

    public Long getId()
    {
        return id;
    }

    public String getName()
    {
        return name;
    }

    public void setName(String name)
    {
        this.name = name;
    }

    public String getModuleNumber()
    {
        return moduleNumber;
    }

    public void setModuleNumber(String moduleNumber)
    {
        this.moduleNumber = moduleNumber;
    }

    public Integer getRecommendedSemester()
    {
        return recommendedSemester;
    }

    public void setRecommendedSemester(Integer recommendedSemester)
    {
        this.recommendedSemester = recommendedSemester;
    }

    public boolean isGradable()
    {
        return gradable;
    }

    public void setGradable(boolean gradable)
    {
        this.gradable = gradable;
    }

    public Integer getEcts()
    {
        return ects;
    }

    public void setEcts(Integer ects)
    {
        this.ects = ects;
    }

    public Integer getWeeklyHours()
    {
        return weeklyHours;
    }

    public void setWeeklyHours(Integer weeklyHours)
    {
        this.weeklyHours = weeklyHours;
    }

    public ModuleType getModuleType()
    {
        return moduleType;
    }

    public void setModuleType(ModuleType moduleType)
    {
        this.moduleType = moduleType;
    }

    public Cycle getCycle()
    {
        return cycle;
    }

    public void setCycle(Cycle cycle)
    {
        this.cycle = cycle;
    }

    public ModuleForm getModuleForm()
    {
        return moduleForm;
    }

    public void setModuleForm(ModuleForm moduleForm)
    {
        this.moduleForm = moduleForm;
    }

    public String getShortName()
    {
        return shortName;
    }

    public void setShortName(String shortName)
    {
        this.shortName = shortName;
    }

    public ModuleDescription getModuleDescription()
    {
        return moduleDescription;
    }

    public void setModuleDescription(ModuleDescription moduleDescription)
    {
        this.moduleDescription = moduleDescription;
    }


    // Kein fester Turnus: SONST und null werden IMMER zusammen behandelt.
    // Solche Module (z. B. Wahlpflicht, AWE, Praktikum, Bachelorarbeit) werden in jedem Semester angeboten.
    // null kann z. B. bei einer neuen StuPO mit leeren Feldern entstehen und darf nie dazu fuehren,
    // dass ein Modul nie einplanbar ist. Diese Methode ist die einzige Stelle fuer diese Regel.
    public boolean hasNoFixedCycle()
    {
        return cycle == null || cycle == Cycle.SONST;
    }
}
