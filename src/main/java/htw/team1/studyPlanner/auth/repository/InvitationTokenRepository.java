package htw.team1.studyPlanner.auth.repository;

import htw.team1.studyPlanner.auth.entity.InvitationToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.Set;

public interface InvitationTokenRepository extends JpaRepository<InvitationToken, Long>
{
    Optional<InvitationToken> findByTokenHash(String tokenHash);
    Optional<InvitationToken> findByUserId(Long userId);
    boolean existsByUserIdAndUsedAtIsNull(Long userId);

    // IDs aller Konten, deren Einladung noch nicht angenommen ist (auch abgelaufene)
    @Query("select t.user.id from InvitationToken t where t.usedAt is null")
    Set<Long> findUserIdsWithOpenInvitation();
}
