package htw.team1.studyPlanner.student.entity;

import htw.team1.studyPlanner.semester.entity.Semester;
import htw.team1.studyPlanner.user.entity.User;
import jakarta.persistence.*;

@Entity
@Table(name = "students")
public class Student
{

    // Primaerschluessel = Primaerschluessel des zugehoerigen Users (gemeinsamer Schluessel)
    @Id
    @Column(name = "fk_user_id")
    private Long id;

    // 1:0..1-Beziehung: Jede Studentin gehoert zu genau einem User.
    // @MapsId uebernimmt die ID des Users als ID der Studentin und ist gleichzeitig der Fremdschluessel.
    @OneToOne(optional = false)
    @MapsId
    @JoinColumn(name = "fk_user_id")
    private User studentUser;

    //TODO soll hierfuer ein enum angelegt werden? welche formen gibt es ausser voll und teilzeit?
    @Column(name = "study_mode")
    private String studyMode;

    //ist string weil sie ja mit s... anfaengt
    @Column(name = "matriculation_number", unique = true)
    private String matriculationNumber;

    @ManyToOne
    @JoinColumn(name ="matriculation_semester", nullable = false)
    private Semester matriculationSemester;

    //TODO wird spaeter eine ManyToOne auf stupo entity
    @Column(name = "fk_regulation_version_id")
    private Long regulationVersion;

    protected Student() {}

    public Student(User studentUser, Semester matriculationSemester)
    {
        this.studentUser = studentUser;
        this.matriculationSemester = matriculationSemester;
    }

    public Long getId()
    {
        return id;
    }

    public User getStudentUser()
    {
        return studentUser;
    }

    public void setStudentUser(User studentUser)
    {
        this.studentUser = studentUser;
    }

    public String getStudyMode()
    {
        return studyMode;
    }

    public void setStudyMode(String studyMode)
    {
        this.studyMode = studyMode;
    }

    public String getMatriculationNumber()
    {
        return matriculationNumber;
    }

    public void setMatriculationNumber(String matriculationNumber)
    {
        this.matriculationNumber = matriculationNumber;
    }

    public Semester getMatriculationSemester()
    {
        return matriculationSemester;
    }

    public void setMatriculationSemester(Semester matriculationSemester)
    {
        this.matriculationSemester = matriculationSemester;
    }

    public Long getRegulationVersion()
    {
        return regulationVersion;
    }

    public void setRegulationVersion(Long regulationVersion)
    {
        this.regulationVersion = regulationVersion;
    }


}
