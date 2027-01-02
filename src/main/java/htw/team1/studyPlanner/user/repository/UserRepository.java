package htw.team1.studyPlanner.user.repository;

import htw.team1.studyPlanner.user.entity.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long>
{
    Optional<User> findByEmailAddress(String emailAddress);
    boolean existsByEmailAddress(String emailAddress);

    // Laedt die Rollen gleich mit, sonst gaebe es pro Konto eine weitere Abfrage
    @EntityGraph(attributePaths = "userRoles")
    List<User> findAllByOrderByUsernameAscIdAsc();
}