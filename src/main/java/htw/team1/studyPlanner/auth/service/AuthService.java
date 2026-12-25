package htw.team1.studyPlanner.auth.service;

import htw.team1.studyPlanner.auth.dto.AuthResponseDTO;
import htw.team1.studyPlanner.auth.dto.LoginRequestDTO;
import htw.team1.studyPlanner.auth.dto.RegisterRequestDTO;
import htw.team1.studyPlanner.exception.ConflictException;
import htw.team1.studyPlanner.exception.InvalidRequestException;
import htw.team1.studyPlanner.security.JwtUtil;
import htw.team1.studyPlanner.semester.entity.Semester;
import htw.team1.studyPlanner.semester.service.SemesterService;
import htw.team1.studyPlanner.student.entity.Student;
import htw.team1.studyPlanner.student.repository.StudentRepository;
import htw.team1.studyPlanner.user.entity.User;
import htw.team1.studyPlanner.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import htw.team1.studyPlanner.enums.Cycle;
import htw.team1.studyPlanner.enums.Role;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.Locale;
import java.util.Set;

@Service
public class AuthService
{
    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final SemesterService semesterService;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository,
                       StudentRepository studentRepository,
                       SemesterService semesterService,
                       PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil)
    {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.semesterService = semesterService;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @Transactional
    public AuthResponseDTO register(RegisterRequestDTO req)
    {
        if (!req.password().equals(req.passwordRepeat()))
            throw new InvalidRequestException("Passwörter stimmen nicht überein");
        // BCrypt verarbeitet hoechstens 72 Bytes (Umlaute/Emojis zaehlen mehrfach)
        if (req.password().getBytes(StandardCharsets.UTF_8).length > 72)
            throw new InvalidRequestException("Das Passwort ist zu lang.");
        validateMatriculationSemester(req.matriculationCycle(), req.matriculationYear());
        String email = normalizeEmail(req.email());
        if (userRepository.existsByEmailAddress(email))
            throw new ConflictException("E-Mail ist bereits registriert");

        // Wer sich selbst registriert, ist immer Studentin
        User user = userRepository.save(new User(email,
                req.username(), passwordEncoder.encode(req.password()), //hasht passwoerter
                Set.of(Role.STUDENT)));
        Semester semester = semesterService.getOrCreate(
                req.matriculationCycle(), req.matriculationYear());
        Student student = new Student(user, semester);
        student.setStudyMode(req.studyMode());
        studentRepository.save(student);

        return new AuthResponseDTO(jwtUtil.generateToken(user.getId()));
    }

    @Transactional
    public AuthResponseDTO login(LoginRequestDTO req)
    {
        User user = userRepository.findByEmailAddress(normalizeEmail(req.email()))
                .filter(u -> u.getArchivedAt() == null)
                .filter(u -> passwordEncoder.matches(req.password(), u.getPassword())) //checked gehashte passwoerter
                .orElseThrow(() -> new BadCredentialsException("Ungueltige Zugangsdaten")); //bewusst nicht eindeutige nachricht
        user.setLastLogin(LocalDateTime.now());
        return new AuthResponseDTO(jwtUtil.generateToken(user.getId()));
    }


    // Prüft, dass der Studienbeginn ein echtes Semester ist und nicht in der Zukunft liegt
    private void validateMatriculationSemester (Cycle cycle,int year){
        if (cycle == Cycle.SONST)
        {
            throw new InvalidRequestException("Der Studienbeginn muss ein Winter- oder Sommersemester sein.");
        }
        if (year > Year.now().getValue())
        {
            throw new InvalidRequestException("Der Studienbeginn darf nicht in der Zukunft liegen.");
        }
    }
    // Vereinheitlicht die E-Mail (ohne Leerzeichen am Rand, nur Kleinbuchstaben), damit Anna@x.de und anna@x.de dasselbe Konto sind
    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}