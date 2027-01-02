package htw.team1.studyPlanner.semesterplan.entity;

import htw.team1.studyPlanner.enums.SemesterPlanType;
import htw.team1.studyPlanner.semester.entity.Semester;
import htw.team1.studyPlanner.user.entity.User;
import jakarta.persistence.*;

@Entity
// Unique-Constraint: ein Plan pro Studentin und Semester; schuetzt auch vor Doppelklick
// (gleichzeitige Anfragen -> 409 ueber den GlobalExceptionHandler).
// TODO: Wenn es mehrere Modulplaene pro Studentin gibt, NICHT entfernen, sondern umstellen auf
//  (fk_module_plan_id, fk_semester_id): ein Plan pro Modulplan und Semester.
@Table(name = "semester_plans", uniqueConstraints = @UniqueConstraint(columnNames = {"fk_user_id", "fk_semester_id"}))
public class SemesterPlan
{

    // Primaerschluessel
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    // Gewuenschte ECTS, null = kein eigenes Ziel, es gilt das allgemeine Ziel des Kontos (User.targetEcts)
    @Column(name = "target_ects")
    private Integer targetEcts;

    //  Gewuenschte SWS
    @Column(name = "target_weekly_hours")
    private Integer targetWeeklyHours;

    @ManyToOne(optional = false)
    @JoinColumn(name = "fk_user_id", nullable = false)
    private User user;

    // Jeder Semesterplan gehoert zu genau einem Semester (viele Plaene -> ein Semester)
    @ManyToOne
    @JoinColumn(name = "fk_semester_id", nullable = false)
    private Semester semester;

    // Gesperrter Plan: Einplanen, Verschieben und Entfernen von Modulen ist nicht mehr moeglich,
    // der Plan wird auch vom globalen "Plan leeren" uebersprungen (siehe EnrollmentService, SemesterPlanService).
    @Column(name = "locked", nullable = false)
    private boolean locked = false;

    // Kennzeichnung als regulaeres, Urlaubs- oder Auslandssemester; neue Plaene sind immer regulaer
    @Enumerated(EnumType.STRING)
    @Column(name = "semester_plan_type", nullable = false)
    private SemesterPlanType semesterPlanType = SemesterPlanType.REGULAER;


    public SemesterPlan()
    {
    }

    public Long getId()
    {
        return id;
    }


    public Integer getTargetEcts()
    {
        return targetEcts;
    }

    public void setTargetEcts(Integer targetEcts)
    {
        this.targetEcts = targetEcts;
    }

    public Integer getTargetWeeklyHours()
    {
        return targetWeeklyHours;
    }

    public void setTargetWeeklyHours(Integer targetWeeklyHours)
    {
        this.targetWeeklyHours = targetWeeklyHours;
    }

    public User getUser()
    {
        return user;
    }

    public void setUser(User user)
    {
        this.user = user;
    }

    public Semester getSemester()
    {
        return semester;
    }

    public void setSemester(Semester semester)
    {
        this.semester = semester;
    }

    public boolean isLocked()
    {
        return locked;
    }

    public void setLocked(boolean locked)
    {
        this.locked = locked;
    }

    public SemesterPlanType getSemesterPlanType()
    {
        return semesterPlanType;
    }

    public void setSemesterPlanType(SemesterPlanType semesterPlanType)
    {
        this.semesterPlanType = semesterPlanType;
    }
}
