package htw.team1.studyPlanner.prerequisite.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import htw.team1.studyPlanner.prerequisite.entity.Prerequisite;

import java.util.List;

public interface PrerequisiteRepository extends JpaRepository<Prerequisite, Long>
{
	// Beide Module gleich mitladen (gegen N+1)
	@Override
	@EntityGraph(attributePaths = {"successorModule", "predecessorModule"})
	List<Prerequisite> findAll();

	List<Prerequisite> findBySuccessorModule_ModuleNumber(String moduleNumber);
}
