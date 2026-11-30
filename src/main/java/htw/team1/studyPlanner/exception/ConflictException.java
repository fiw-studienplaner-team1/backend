package htw.team1.studyPlanner.exception;


// 409 Conflict: Anfrage ist gueltig, kollidiert aber mit dem aktuellen Datenstand
// (z. B. Modul schon im Plan, Modul nicht angeboten, Semesterplan existiert schon)
public class ConflictException extends RuntimeException
{
    public ConflictException(String message)
    {
        super(message);
    }
}