package htw.team1.studyPlanner.exception;

// 403 Forbidden: Zugangsdaten stimmen, aber die E-Mail-Adresse ist noch nicht bestaetigt
public class EmailNotVerifiedException extends RuntimeException
{
    public EmailNotVerifiedException(String message)
    {
        super(message);
    }
}
