package htw.team1.studyPlanner.student.controller;

import htw.team1.studyPlanner.student.dto.SemesterOfStudyResponseDTO;
import htw.team1.studyPlanner.student.dto.StudentProfileResponseDTO;
import htw.team1.studyPlanner.student.service.StudentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/students")
public class StudentController
{

    // Logger fuer Meldungen in der Konsole
    private final Logger LOG = LoggerFactory.getLogger(getClass());

    private final StudentService studentService;

    public StudentController(StudentService studentService)
    {
        this.studentService = studentService;
    }

    // GET /students/me/semester-of-study - Fachsemester und Regelstudienzeit der angemeldeten Studentin
    // "me" statt einer ID wie bei GET /users/me: Wer anfragt, steht schon im Token.
    // 200 OK | 401 nicht angemeldet | 404 Konto ohne Studierendenprofil (z. B. Lehrende)
    @GetMapping("/me/semester-of-study")
    public ResponseEntity<SemesterOfStudyResponseDTO> getSemesterOfStudy(@AuthenticationPrincipal Long userId)
    {
        LOG.info("Fachsemester des angemeldeten Kontos wird abgerufen");

        return ResponseEntity.ok(this.studentService.getSemesterOfStudy(userId));
    }

    // GET /students/me - Profil- und Studiendaten der angemeldeten Studentin fuer die Seite "Mein Profil"
    // 200 OK | 401 nicht angemeldet | 404 Konto ohne Studierendenprofil (z. B. Lehrende)
    @GetMapping("/me")
    public ResponseEntity<StudentProfileResponseDTO> getStudentProfile(@AuthenticationPrincipal Long userId)
    {
        LOG.info("Profil des angemeldeten Kontos wird abgerufen");

        return ResponseEntity.ok(this.studentService.getStudentProfile(userId));
    }
}
