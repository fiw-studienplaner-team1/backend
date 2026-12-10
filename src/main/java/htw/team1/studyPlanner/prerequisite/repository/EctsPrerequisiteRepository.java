package htw.team1.studyPlanner.prerequisite.repository;

import htw.team1.studyPlanner.prerequisite.entity.EctsPrerequisite;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Fuer Vorraussetzungen, die keine Module sind
public interface EctsPrerequisiteRepository extends JpaRepository<EctsPrerequisite, Long>
{
    List<EctsPrerequisite> findEctsPrerequisitesByStudyModule_ModuleNumber(String moduleNumber);
}
