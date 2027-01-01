package htw.team1.studyPlanner.statistics.repository;

import htw.team1.studyPlanner.statistics.entity.AnonymizationConfig;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AnonymizationConfigRepository extends JpaRepository<AnonymizationConfig, Long> {
}