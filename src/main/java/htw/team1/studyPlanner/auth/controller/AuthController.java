package htw.team1.studyPlanner.auth.controller;

import htw.team1.studyPlanner.auth.dto.AuthResponseDTO;
import htw.team1.studyPlanner.auth.dto.LoginRequestDTO;
import htw.team1.studyPlanner.auth.dto.RegisterRequestDTO;
import htw.team1.studyPlanner.auth.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth") //nur diese endpunkte und swagger sind ohne gueltigen token erreichbar
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService)
    {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponseDTO> register(@Valid @RequestBody RegisterRequestDTO req)
    {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(req));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginRequestDTO req)
    {
        return ResponseEntity.ok(authService.login(req));
    }
}
