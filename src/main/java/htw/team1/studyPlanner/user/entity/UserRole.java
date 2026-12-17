package htw.team1.studyPlanner.user.entity;

import htw.team1.studyPlanner.enums.Role;
import jakarta.persistence.*;

import java.time.LocalDateTime;

// Eine Rolle, die einem User zugewiesen ist
// TODO: Sobald Admins Rollen vergeben und entziehen koennen, jede Aenderung in einer eigenen
//  Tabelle festhalten (User, Rolle, Aktion, Admin, Zeitpunkt). Hier stehen nur die aktuellen Rollen.
@Entity
@Table(name = "user_roles",
        uniqueConstraints = @UniqueConstraint(columnNames = {"fk_user_id", "role"}))
public class UserRole
{

    // Primaerschluessel, wird von der Datenbank vergeben
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "fk_user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private Role role;

    // Zeitpunkt, zu dem die Rolle vergeben wurde
    @Column(name = "assigned_at", nullable = false)
    private LocalDateTime assignedAt;

    // Wird von JPA benoetigt
    protected UserRole()
    {
    }

    // Der Zeitpunkt der Vergabe wird automatisch gesetzt.
    public UserRole(User user, Role role)
    {
        this.user = user;
        this.role = role;
        this.assignedAt = LocalDateTime.now();
    }

    public Long getId()
    {
        return id;
    }

    public User getUser()
    {
        return user;
    }

    public Role getRole()
    {
        return role;
    }

    public LocalDateTime getAssignedAt()
    {
        return assignedAt;
    }
}
