package htw.team1.studyPlanner.lecturer.entity;

import htw.team1.studyPlanner.user.entity.User;
import jakarta.persistence.*;

// Daten, die nur Lehrende haben
// TODO: Sprechzeiten (office_hours) und Raum (office_location) kommen mit dem Profil fuer Lehrende
@Entity
@Table(name = "lecturers")
public class Lecturer
{

    // Primaerschluessel = Primaerschluessel des zugehoerigen Users (gemeinsamer Schluessel)
    @Id
    @Column(name = "fk_user_id")
    private Long id;

    // 1:0..1-Beziehung: Jede Lehrende gehoert zu genau einem User.
    // @MapsId uebernimmt die ID des Users als ID der Lehrenden und ist gleichzeitig der Fremdschluessel.
    @OneToOne(optional = false)
    @MapsId
    @JoinColumn(name = "fk_user_id")
    private User lecturerUser;

    // Akademischer Titel, z. B. "Prof. Dr.", darf fehlen
    @Column(name = "title")
    private String title;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    // Wird von JPA benoetigt
    protected Lecturer()
    {
    }

    public Lecturer(User lecturerUser, String title, String firstName, String lastName)
    {
        this.lecturerUser = lecturerUser;
        this.title = title;
        this.firstName = firstName;
        this.lastName = lastName;
    }

    public Long getId()
    {
        return id;
    }

    public User getLecturerUser()
    {
        return lecturerUser;
    }

    public String getTitle()
    {
        return title;
    }

    public String getFirstName()
    {
        return firstName;
    }

    public String getLastName()
    {
        return lastName;
    }
}
