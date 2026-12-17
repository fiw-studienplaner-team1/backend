package htw.team1.studyPlanner.user.repository;

import htw.team1.studyPlanner.enums.Role;
import htw.team1.studyPlanner.user.entity.User;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class UserRepositoryTest
{
    @Autowired
    private UserRepository userRepository;

    @Test
    void saveAndFindByEmailAddress_ShouldPersistUserAndCreationTime()
    {
        String email = "repository-" + java.util.UUID.randomUUID() + "@example.com";
        User saved = userRepository.saveAndFlush(new User(email, "Repository Test", "password-hash", Set.of(Role.STUDENT)));

        User found = userRepository.findByEmailAddress(email).orElseThrow();

        assertThat(found.getId()).isEqualTo(saved.getId());
        assertThat(found.getUsername()).isEqualTo("Repository Test");
        assertThat(found.getCreatedAt()).isNotNull();
        assertThat(userRepository.existsByEmailAddress(email)).isTrue();
    }

    @Test
    void save_WithSeveralRoles_ShouldPersistAllRoles()
    {
        String email = "roles-" + java.util.UUID.randomUUID() + "@example.com";
        userRepository.saveAndFlush(new User(email, "Test Lehrende", "password-hash",
                Set.of(Role.LECTURER, Role.ADMIN)));

        User found = userRepository.findByEmailAddress(email).orElseThrow();

        assertThat(found.getRoles()).containsExactlyInAnyOrder(Role.LECTURER, Role.ADMIN);
    }

    @Test
    void save_WithoutRole_ShouldBeRejected()
    {
        String email = "no-role-" + java.util.UUID.randomUUID() + "@example.com";
        User user = new User(email, "Ohne Rolle", "password-hash", Set.of());

        assertThatThrownBy(() -> userRepository.saveAndFlush(user))
                .isInstanceOf(ConstraintViolationException.class);
        assertThat(userRepository.existsByEmailAddress(email)).isFalse();
    }
}