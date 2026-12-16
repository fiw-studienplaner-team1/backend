package htw.team1.studyPlanner.student.repository;

import htw.team1.studyPlanner.enums.Cycle;
import htw.team1.studyPlanner.enums.Role;
import htw.team1.studyPlanner.semester.entity.Semester;
import htw.team1.studyPlanner.semester.service.SemesterService;
import htw.team1.studyPlanner.student.entity.Student;
import htw.team1.studyPlanner.user.entity.User;
import htw.team1.studyPlanner.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class StudentRepositoryTest
{
    @Autowired
    private StudentRepository studentRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private SemesterService semesterService;

    @Test
    void save_ShouldUseUserIdAsStudentIdAndKeepMatriculationSemester()
    {
        User user = userRepository.saveAndFlush(new User(
                "student-" + java.util.UUID.randomUUID() + "@example.com", "Student Test", "password-hash", Set.of(Role.STUDENT)));
        Semester semester = semesterService.getOrCreate(Cycle.SOSE, 2041);

        Student saved = studentRepository.saveAndFlush(new Student(user, semester));

        Student found = studentRepository.findById(user.getId()).orElseThrow();
        assertThat(saved.getId()).isEqualTo(user.getId());
        assertThat(found.getStudentUser().getId()).isEqualTo(user.getId());
        assertThat(found.getMatriculationSemester().getId()).isEqualTo(semester.getId());
    }
}