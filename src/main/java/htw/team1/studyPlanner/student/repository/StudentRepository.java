package htw.team1.studyPlanner.student.repository;

import htw.team1.studyPlanner.student.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

// Die ID einer Studentin ist die ID ihres Users (Long)
public interface StudentRepository extends JpaRepository<Student, Long> {
}
