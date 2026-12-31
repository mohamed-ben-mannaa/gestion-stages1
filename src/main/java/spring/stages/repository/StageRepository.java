package spring.stages.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.*;

public interface StageRepository extends JpaRepository<Stage, Long> {
	List<Stage> findByEtudiantId(Long id);

	List<Stage> findByEnseignantId(Long id);

	long countByStatut(StatutStage statut);

	long countByEnseignantIsNull();

	@Query("select s.entreprise.nom, count(s) from Stage s group by s.entreprise.nom order by count(s) desc")
	List<Object[]> compterParEntreprise();
}
