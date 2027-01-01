package htw.team1.studyPlanner.auth.controller;

import htw.team1.studyPlanner.auth.dto.AuthResponseDTO;
import htw.team1.studyPlanner.auth.dto.LoginRequestDTO;
import htw.team1.studyPlanner.auth.dto.RegisterRequestDTO;
import htw.team1.studyPlanner.auth.dto.ResendVerificationRequestDTO;
import htw.team1.studyPlanner.auth.dto.VerifyEmailRequestDTO;
import htw.team1.studyPlanner.auth.service.AuthService;
import htw.team1.studyPlanner.auth.service.EmailVerificationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth") //nur diese endpunkte und swagger sind ohne gueltigen token erreichbar
public class AuthController {
    private final AuthService authService;
    private final EmailVerificationService emailVerificationService;

    public AuthController(AuthService authService, EmailVerificationService emailVerificationService)
    {
        this.authService = authService;
        this.emailVerificationService = emailVerificationService;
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
}
