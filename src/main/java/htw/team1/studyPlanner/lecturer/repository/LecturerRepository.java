package htw.team1.studyPlanner.lecturer.repository;

import htw.team1.studyPlanner.lecturer.entity.Lecturer;
import org.springframework.data.jpa.repository.JpaRepository;

// Die ID einer Lehrenden ist die ID ihres Users (Long)
public interface LecturerRepository extends JpaRepository<Lecturer, Long>
{
}
