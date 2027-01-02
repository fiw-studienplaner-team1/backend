package htw.team1.studyPlanner.user.entity;

import htw.team1.studyPlanner.enums.Role;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotEmpty;
import org.hibernate.annotations.ColumnDefault;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Entity
@Table(name = "users")
public class User
{

    // Primaerschluessel, wird von der Datenbank vergeben
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    // E-Mail fuer den Login, eindeutig
    @Column(name = "email_address", nullable = false, unique = true)
    private String emailAddress;

    // Benutzername im System, bewusst NICHT eindeutig
    @Column(name = "username", nullable = false)
    private String username;

    // Hier steht nur der BCrypt-Hash, niemals das Klartext-Passwort
    @Column(name = "password", nullable = false)
    private String password;

    // Zeitpunkt der Registrierung
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    // Soft-Delete: gesetzt = Account archiviert, Login nicht mehr erlaubt
    // TODO: Endpunkt zum Archivieren eines Kontos anlegen, bisher setzt die App den Wert nirgends.
    //  Das Konto, seine Rollen und seine Plaene bleiben dabei gespeichert.
    @Column(name = "archived_at")
    private LocalDateTime archivedAt;

    // Zeitpunkt des letzten erfolgreichen Logins
    @Column(name = "last_login")
    private LocalDateTime lastLogin;

    // Zeitpunkt, zu dem die E-Mail-Adresse bestaetigt wurde. Leer = noch nicht bestaetigt, Login nicht erlaubt
    @Column(name = "email_verified_at")
    private LocalDateTime emailVerifiedAt;

    // Allgemeines ECTS-Ziel pro Semester. Gilt fuer alle Semesterplaene ohne eigenes Ziel.
    // DB-Standardwert 30, weil schon Konten in der Datenbank stehen.
    @Column(name = "target_ects", nullable = false)
    @ColumnDefault("30")
    private int targetEcts = 30;

    // Rollen des Kontos, mindestens eine.
    // EAGER: Die Rollen werden immer sofort zusammen mit dem User geladen.
    @NotEmpty
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private Set<UserRole> userRoles = new HashSet<>();

    protected User()
    {
        // Leerer Konstruktor nur fuer JPA/Hibernate
    }

    // Ein User wird nur mit E-Mail, Username, Passwort-Hash und Rollen angelegt.
    // Der Registrierungszeitpunkt wird automatisch gesetzt.
    public User(String emailAddress, String username, String password, Set<Role> roles)
    {
        this.emailAddress = emailAddress;
        this.username = username;
        this.password = password;
        this.createdAt = LocalDateTime.now();
        for (Role role : roles)
        {
            this.userRoles.add(new UserRole(this, role));
        }
    }

    public Long getId()
    {
        return id;
    }

    public String getEmailAddress()
    {
        return emailAddress;
    }

    public String getUsername()
    {
        return username;
    }

    public String getPassword()
    {
        return password;
    }

    public LocalDateTime getCreatedAt()
    {
        return createdAt;
    }

    public LocalDateTime getArchivedAt()
    {
        return archivedAt;
    }

    public void setArchivedAt(LocalDateTime archivedAt)
    {
        this.archivedAt = archivedAt;
    }

    public LocalDateTime getLastLogin()
    {
        return lastLogin;
    }

    public void setLastLogin(LocalDateTime lastLogin)
    {
        this.lastLogin = lastLogin;
    }

    public LocalDateTime getEmailVerifiedAt()
    {
        return emailVerifiedAt;
    }

    public void setEmailVerifiedAt(LocalDateTime emailVerifiedAt)
    {
        this.emailVerifiedAt = emailVerifiedAt;
    }

    public int getTargetEcts()
    {
        return targetEcts;
    }

    public void setTargetEcts(int targetEcts)
    {
        this.targetEcts = targetEcts;
    }

    public Set<Role> getRoles()
    {
        return userRoles.stream().map(UserRole::getRole).collect(Collectors.toSet());
    }
}