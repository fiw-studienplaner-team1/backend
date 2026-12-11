package htw.team1.studyPlanner.user.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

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
    @Column(name = "archived_at")
    private LocalDateTime archivedAt;

    // Zeitpunkt des letzten erfolgreichen Logins
    @Column(name = "last_login")
    private LocalDateTime lastLogin;

    // Wird von JPA benoetigt
    public User() {}

    // Ein User wird nur mit E-Mail, Username und Passwort-Hash angelegt.
    // Der Registrierungszeitpunkt wird automatisch gesetzt.
    public User(String emailAddress, String username, String password)
    {
        this.emailAddress = emailAddress;
        this.username = username;
        this.password = password;
        this.createdAt = LocalDateTime.now();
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
}