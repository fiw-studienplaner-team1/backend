package htw.team1.studyPlanner.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler; //Mir ist aufgefallen, dass dieser Import nicht genutzt wird. Löschen?
import org.springframework.security.access.AccessDeniedException;

import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler; //Mir ist aufgefallen, dass dieser Import nicht genutzt wird. Löschen?
import org.springframework.security.access.AccessDeniedException;
import java.time.Instant;
import java.util.stream.Collectors;

// Zentrale Fehlerbehandlung: 
//   400 Bad Request  InvalidRequestException, kaputtes JSON, falscher Typ in der URL, Validierungsfehler
//   401 Unauthorized bei falschen Login-Daten
//   403 Forbidden    EmailNotVerifiedException (Login vor der E-Mail-Bestaetigung)
//   403 Forbidden    AccessDeniedException (eingeloggt, aber nicht die berechtigende Rolle)
//   404 Not Found    ResourceNotFoundException
//   409 Conflict     ConflictException, DataIntegrityViolationException (gleichzeitige Doppel-Anfrage)
//   410 Gone         LinkExpiredException
//   500              alles andere (Fallback, wird geloggt)

@RestControllerAdvice
public class GlobalExceptionHandler
{

    // Logger fuer Meldungen in der Konsole
    private final Logger LOG = LoggerFactory.getLogger(getClass());

    // 404 Not Found
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex, HttpServletRequest request)
    {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    // 400 Bad Request
    @ExceptionHandler(InvalidRequestException.class)
    public ResponseEntity<ErrorResponse> handleInvalid(InvalidRequestException ex, HttpServletRequest request)
    {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    // 409 Conflict
    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ErrorResponse> handleConflict(ConflictException ex, HttpServletRequest request)
    {
        return build(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    // 409 Conflict: ein Unique-Constraint der Datenbank hat angeschlagen, z. B. weil zwei gleiche Anfragen
    // gleichzeitig kamen (Doppelklick). Die DB-Meldung wird nur geloggt, nicht ans Frontend geschickt.
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrity(DataIntegrityViolationException ex, HttpServletRequest request)
    {
        LOG.warn("Datenbank-Constraint verletzt bei {}: {}", request.getRequestURI(), ex.getMostSpecificCause().getMessage());
        return build(HttpStatus.CONFLICT, "Die Daten wurden gerade geaendert. Bitte neu laden.", request);
    }

    // 403 Forbidden: eingelogggt, aber ohne die passende Rolle (@PreAthorize)
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(AccessDeniedException ex, HttpServletRequest request)
    {
        return build(HttpStatus.FORBIDDEN, "Keine Berechtigung fuer diese Aktion.", request);
    }

    // 400 Bad Request: fehlender oder nicht lesbarer Request-Body (z. B. leerer PUT-Body beim Verschieben)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadable(HttpMessageNotReadableException ex, HttpServletRequest request)
    {
        return build(HttpStatus.BAD_REQUEST, "Request-Body fehlt oder ist ungueltig.", request);
    }

    // 400 Bad Request: ungueltiger Pfadparameter, z. B. nicht-numerische enrollmentId in der URL
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex, HttpServletRequest request)
    {
        return build(HttpStatus.BAD_REQUEST, "Ungueltiger Parameter: " + ex.getName(), request);
    }

    //400 Bad Request: validierungsfehler z.b. keine email bei registrierung
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request)
    {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return build(HttpStatus.BAD_REQUEST, message, request);
    }

    // Fallback fuer alles, was oben nicht abgefangen wird.
    // Spring-eigene Fehler bringen ihren Status selbst mit und behalten ihn
    // (z. B. 404 unbekannter Pfad, 405 falsche HTTP-Methode).
    // Alles andere ist ein Programmierfehler: 500 Internal Server Error, mit Stacktrace im Log.
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception ex, HttpServletRequest request)
    {
        if (ex instanceof org.springframework.web.ErrorResponse springError)
        {
            HttpStatus status = HttpStatus.valueOf(springError.getStatusCode().value());
            return build(status, springError.getBody().getDetail(), request);
        }
        LOG.error("Unerwarteter Fehler bei {}", request.getRequestURI(), ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Unerwarteter Fehler im Server.", request);
    }

    // 401: unauthorisierter zugangsversuch mit falschen login-daten
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleBadCredentials(BadCredentialsException ex, HttpServletRequest request)
    {
        return build(HttpStatus.UNAUTHORIZED, ex.getMessage(), request);
    }

    // 403 Forbidden: Login, bevor die E-Mail-Adresse bestaetigt ist
    @ExceptionHandler(EmailNotVerifiedException.class)
    public ResponseEntity<ErrorResponse> handleEmailNotVerified(EmailNotVerifiedException ex, HttpServletRequest request)
    {
        return build(HttpStatus.FORBIDDEN, ex.getMessage(), request);
    }

    // 410 Gone: abgelaufener Bestaetigungslink
    @ExceptionHandler(LinkExpiredException.class)
    public ResponseEntity<ErrorResponse> handleLinkExpired(LinkExpiredException ex, HttpServletRequest request)
    {
        return build(HttpStatus.GONE, ex.getMessage(), request);
    }


    private ResponseEntity<ErrorResponse> build(HttpStatus status, String message, HttpServletRequest request)
    {
        ErrorResponse body = new ErrorResponse(
                Instant.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                request.getRequestURI()
        );
        return ResponseEntity.status(status).body(body);
    }
}
