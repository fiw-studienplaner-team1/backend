package htw.team1.studyPlanner.user.repository;

import htw.team1.studyPlanner.enums.Role;
import htw.team1.studyPlanner.user.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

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
}