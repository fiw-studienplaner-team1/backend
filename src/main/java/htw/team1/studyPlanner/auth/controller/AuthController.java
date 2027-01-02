package htw.team1.studyPlanner.auth.controller;

import htw.team1.studyPlanner.auth.dto.AcceptInvitationRequestDTO;
import htw.team1.studyPlanner.auth.dto.AuthResponseDTO;
import htw.team1.studyPlanner.auth.dto.LoginRequestDTO;
import htw.team1.studyPlanner.auth.dto.RegisterRequestDTO;
import htw.team1.studyPlanner.auth.dto.ResendVerificationRequestDTO;
import htw.team1.studyPlanner.auth.dto.VerifyEmailRequestDTO;
import htw.team1.studyPlanner.auth.service.AuthService;
import htw.team1.studyPlanner.auth.service.EmailVerificationService;
import htw.team1.studyPlanner.auth.service.InvitationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth") //nur diese endpunkte und swagger sind ohne gueltigen token erreichbar
public class AuthController {
    private final AuthService authService;
    private final EmailVerificationService emailVerificationService;
    private final InvitationService invitationService;

    public AuthController(AuthService authService, EmailVerificationService emailVerificationService,
                          InvitationService invitationService)
    {
        this.authService = authService;
        this.emailVerificationService = emailVerificationService;
        this.invitationService = invitationService;
    }

    @PostMapping("/register")
    public ResponseEntity<Void> register(@Valid @RequestBody RegisterRequestDTO req)
    {
        authService.register(req);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginRequestDTO req)
    {
        return ResponseEntity.ok(authService.login(req));
    }

    @PostMapping("/verify-email")
    public ResponseEntity<Void> verifyEmail(@Valid @RequestBody VerifyEmailRequestDTO req)
    {
        emailVerificationService.verify(req.token());
        return ResponseEntity.noContent().build();
    }

    // Antwortet immer gleich, egal ob es das Konto gibt
    @PostMapping("/resend-verification")
    public ResponseEntity<Void> resendVerification(@Valid @RequestBody ResendVerificationRequestDTO req)
    {
        authService.resendVerification(req);
        return ResponseEntity.noContent().build();
    }

    // Eingeladene legen ihr Passwort fest, danach koennen sie sich anmelden
    // 204 No Content | 400 Passwort ungueltig | 404 Link falsch oder ersetzt | 409 schon benutzt | 410 abgelaufen
    @PostMapping("/accept-invitation")
    public ResponseEntity<Void> acceptInvitation(@Valid @RequestBody AcceptInvitationRequestDTO req)
    {
        invitationService.accept(req.token(), req.password(), req.passwordRepeat());
        return ResponseEntity.noContent().build();
    }
}
