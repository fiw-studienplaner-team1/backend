package htw.team1.studyPlanner.lecturer.controller;

import htw.team1.studyPlanner.auth.service.InvitationService;
import htw.team1.studyPlanner.lecturer.dto.LecturerRequestDTO;
import htw.team1.studyPlanner.lecturer.service.LecturerService;
import htw.team1.studyPlanner.user.dto.AccountResponseDTO;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

// Konten fuer Lehrende anlegen und einladen, nur fuer Admins
@RestController
@RequestMapping("/admin/lecturers")
@PreAuthorize("hasRole('ADMIN')")
public class AdminLecturerController
{

    // Logger fuer Meldungen in der Konsole
    private final Logger LOG = LoggerFactory.getLogger(getClass());

    private final LecturerService lecturerService;
    private final InvitationService invitationService;

    public AdminLecturerController(LecturerService lecturerService, InvitationService invitationService)
    {
        this.lecturerService = lecturerService;
        this.invitationService = invitationService;
    }

    // POST /admin/lecturers - legt ein Konto an und verschickt die Einladung
    // 201 Created | 400 ungueltige Angaben | 401 nicht angemeldet | 403 keine ADMIN-Rolle | 409 E-Mail schon vorhanden
    @PostMapping
    public ResponseEntity<AccountResponseDTO> createLecturer(@Valid @RequestBody LecturerRequestDTO req)
    {
        LOG.info("Lehrendenkonto wird angelegt");

        return ResponseEntity.status(HttpStatus.CREATED).body(lecturerService.createAndInvite(req));
    }

    // POST /admin/lecturers/{userId}/invitation - sendet die Einladung erneut, der alte Link gilt dann nicht mehr
    // 204 No Content | 401 nicht angemeldet | 403 keine ADMIN-Rolle | 404 keine Einladung | 409 schon angenommen oder archiviert
    @PostMapping("/{userId}/invitation")
    public ResponseEntity<Void> resendInvitation(@PathVariable Long userId)
    {
        LOG.info("Einladung fuer Konto {} wird erneut gesendet", userId);

        invitationService.resend(userId);
        return ResponseEntity.noContent().build();
    }
}
