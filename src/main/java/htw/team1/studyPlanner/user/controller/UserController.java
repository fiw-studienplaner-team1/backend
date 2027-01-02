package htw.team1.studyPlanner.user.controller;

import htw.team1.studyPlanner.user.dto.TargetEctsRequestDTO;
import htw.team1.studyPlanner.user.dto.TargetEctsResponseDTO;
import htw.team1.studyPlanner.user.dto.UserResponseDTO;
import htw.team1.studyPlanner.user.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UserController
{

    // Logger fuer Meldungen in der Konsole
    private final Logger LOG = LoggerFactory.getLogger(getClass());

    private final UserService userService;

    public UserController(UserService userService)
    {
        this.userService = userService;
    }

    // GET /users/me - liefert Name und Rollen des angemeldeten Kontos
    // "me" statt einer ID: Wer anfragt, steht schon im Token (@AuthenticationPrincipal).
    // So braucht das Frontend keine ID, und niemand kann fremde Konten abrufen.
    // 200 OK | 401 nicht angemeldet
    @GetMapping("/me")
    public ResponseEntity<UserResponseDTO> getCurrentUser(@AuthenticationPrincipal Long userId)
    {
        LOG.info("Angemeldetes Konto wird abgerufen");

        return ResponseEntity.ok(this.userService.findById(userId));
    }

    // GET /users/me/target-ects - allgemeines ECTS-Ziel pro Semester des angemeldeten Kontos
    // Gilt fuer alle Semesterplaene ohne eigenes Ziel, Standard ist 30.
    // 200 OK | 401 nicht angemeldet
    @GetMapping("/me/target-ects")
    public ResponseEntity<TargetEctsResponseDTO> getTargetEcts(@AuthenticationPrincipal Long userId)
    {
        LOG.info("Allgemeines ECTS-Ziel wird abgerufen");
        return ResponseEntity.ok(this.userService.getTargetEcts(userId));
    }

    // PUT /users/me/target-ects - aendert allgemeines ECTS-Ziel pro Semester des angemeldeten Kontos
    // Gilt fuer alle Semesterplaene ohne eigenes Ziel.
    // 200 OK | 400 Wert fehlt oder liegt nicht zwischen 0 und 50 | 401 nicht angemeldet
    @PutMapping("/me/target-ects")
    public ResponseEntity<TargetEctsResponseDTO> setTargetEcts(@AuthenticationPrincipal Long userId,
                                                               @RequestBody TargetEctsRequestDTO request)
    {
        LOG.info("Allgemeines ECTS-Ziel wird geaendert");
        return ResponseEntity.ok(this.userService.setTargetEcts(userId, request));
    }
}
