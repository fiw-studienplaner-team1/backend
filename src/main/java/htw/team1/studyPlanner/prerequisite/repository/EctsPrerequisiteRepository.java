package htw.team1.studyPlanner.prerequisite.repository;

import htw.team1.studyPlanner.prerequisite.entity.EctsPrerequisite;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Fuer Vorraussetzungen, die keine Module sind
public interface EctsPrerequisiteRepository extends JpaRepository<EctsPrerequisite, Long>
{
    // Modul gleich mitladen (gegen N+1)
    @Override
    @EntityGraph(attributePaths = "studyModule")
    List<EctsPrerequisite> findAll();

    List<EctsPrerequisite> findEctsPrerequisitesByStudyModule_ModuleNumber(String moduleNumber);
}
