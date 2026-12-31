package htw.team1.studyPlanner.exception;

// 410 Gone: Der Link war gueltig, ist aber abgelaufen
public class LinkExpiredException extends RuntimeException
{
    public LinkExpiredException(String message)
    {
        super(message);
    }
}
