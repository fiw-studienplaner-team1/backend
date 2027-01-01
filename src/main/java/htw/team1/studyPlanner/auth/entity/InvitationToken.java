package htw.team1.studyPlanner.auth.entity;

import htw.team1.studyPlanner.user.entity.User;
import jakarta.persistence.*;

import java.time.LocalDateTime;

// Token aus dem Einladungslink, hoechstens eins pro User: Ein neuer Link ueberschreibt den alten.
// Eigene Tabelle statt email_verification_tokens, weil dieser Link ein Passwort setzen darf
// und nicht mit einem Bestaetigungslink verwechselt werden darf.
// Benutzte Tokens bleiben gespeichert, damit "schon benutzt" von "falsch" unterscheidbar ist.
@Entity
@Table(name = "invitation_tokens")
public class InvitationToken
{

    // Primaerschluessel, wird von der Datenbank vergeben
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "fk_user_id", nullable = false, unique = true)
    private User user;

    // Nur der SHA-256-Hash, das Token selbst steht ausschliesslich in der E-Mail
    @Column(name = "token_hash", nullable = false, unique = true, length = 64)
    private String tokenHash;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    // Gesetzt = Einladung wurde angenommen
    @Column(name = "used_at")
    private LocalDateTime usedAt;

    // Wird von JPA benoetigt
    protected InvitationToken()
    {
    }

    public InvitationToken(User user)
    {
        this.user = user;
    }

    // Setzt einen neuen Link, der bisherige ist danach ungueltig
    public void renew(String tokenHash, LocalDateTime expiresAt)
    {
        this.tokenHash = tokenHash;
        this.expiresAt = expiresAt;
        this.usedAt = null;
    }

    public Long getId()
    {
        return id;
    }

    public User getUser()
    {
        return user;
    }

    public String getTokenHash()
    {
        return tokenHash;
    }

    public LocalDateTime getExpiresAt()
    {
        return expiresAt;
    }

    public LocalDateTime getUsedAt()
    {
        return usedAt;
    }

    public void setUsedAt(LocalDateTime usedAt)
    {
        this.usedAt = usedAt;
    }
}
