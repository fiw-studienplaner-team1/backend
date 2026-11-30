package htw.team1.studyPlanner.exception;

// 404 Not Found: eine referenzierte Ressource (Semesterplan, Belegung, ...) existiert nicht.

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
