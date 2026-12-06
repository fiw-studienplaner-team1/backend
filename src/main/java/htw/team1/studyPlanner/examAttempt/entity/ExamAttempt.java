package htw.team1.studyPlanner.examAttempt.entity;

import htw.team1.studyPlanner.enrollment.entity.Enrollment;
import htw.team1.studyPlanner.enums.ExamStatus;
import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "exam_attempts"
, uniqueConstraints =  @UniqueConstraint(columnNames = {"fk_enrollment_id", "attempt_number"})
)

public class ExamAttempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    //Die Versuchsnummer
    @Column(name = "attempt_number")
    private Integer attemptNumber;

    //zugehörige Belegung
    @ManyToOne
    @JoinColumn(name = "fk_enrollment_id", nullable = false)
    private Enrollment enrollment;

    @Column(name = "grade", precision = 2, scale = 1)
    private BigDecimal grade;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ExamStatus status;


    public ExamAttempt() {}

    public Long getId()
    {
        return id;
    }

    public Integer getAttemptNumber()
    {
        return attemptNumber;
    }

    public void setAttemptNumber( Integer attemptNumber )
    {
        this.attemptNumber = attemptNumber;
    }
    public Enrollment getEnrollment()
    {
        return enrollment;
    }
    public void setEnrollment( Enrollment enrollment )
    {
        this.enrollment = enrollment;
    }

    public BigDecimal getGrade()
    {
       return grade;
    }
    public void setGrade( BigDecimal grade )
    {
        this.grade = grade;
    }

    public ExamStatus getStatus() {
        return status;
    }

    public void setStatus( ExamStatus status )
    {
        this.status = status;
    }
}
