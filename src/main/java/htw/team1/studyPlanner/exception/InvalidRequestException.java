package htw.team1.studyPlanner.exception;

// 400 Bad Request: Eingabe ist ungueltig (z. B. Request-Body fehlt oder Quell- und
// Ziel-Semesterplan identisch sind).

public class InvalidRequestException extends RuntimeException {
    public InvalidRequestException(String message) {
        super(message);
    }
}
