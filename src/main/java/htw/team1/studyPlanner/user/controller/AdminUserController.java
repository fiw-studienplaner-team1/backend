package htw.team1.studyPlanner.user.controller;

import htw.team1.studyPlanner.enums.AccountStatus;
import htw.team1.studyPlanner.user.dto.AccountResponseDTO;
import htw.team1.studyPlanner.user.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Benutzerliste fuer die Seite "Benutzer & Rollen", nur fuer Admins
@RestController
@RequestMapping("/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController
{

    // Logger fuer Meldungen in der Konsole
    private final Logger LOG = LoggerFactory.getLogger(getClass());

    private final UserService userService;

    public AdminUserController(UserService userService)
    {
        this.userService = userService;
    }

    // GET /admin/users?status=INVITED - alle Konten, optional nach Status gefiltert
    // 200 OK | 400 unbekannter Status | 401 nicht angemeldet | 403 keine ADMIN-Rolle
    @GetMapping
    public ResponseEntity<List<AccountResponseDTO>> getAccounts(@RequestParam(required = false) AccountStatus status)
    {
        LOG.info("Benutzerliste wird abgerufen");

        return ResponseEntity.ok(userService.findAccounts(status));
    }
}
