package htw.team1.studyPlanner.auth.event;

// Wird veroeffentlicht, sobald ein neuer Bestaetigungslink erzeugt wurde.
// token ist der Klartext fuer den Link, er darf nicht geloggt werden.
public record VerificationMailRequestedEvent(String email, String username, String token)
{
    // Ohne Token, damit er nicht ueber eine Log-Ausgabe des Events sichtbar wird
    @Override
    public String toString()
    {
        return "VerificationMailRequestedEvent";
    }
}
