package htw.team1.studyPlanner.prerequisite.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import htw.team1.studyPlanner.prerequisite.entity.Prerequisite;

import java.util.List;


//TODO erweitern um nicht-Modul-Vorraussetzung-abfragen
public interface PrerequisiteRepository extends JpaRepository<Prerequisite, Long>
{
	List<Prerequisite> findBySuccessorModule_ModuleNumber(String moduleNumber);

	List<Prerequisite> findByPredecessorModule_ModuleNumber(String moduleNumber);
}
