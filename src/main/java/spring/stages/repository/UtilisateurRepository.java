package spring.stages.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.*;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {
	Optional<Utilisateur> findByUsername(String username);

	Optional<Utilisateur> findByEtudiantId(Long id);

	Optional<Utilisateur> findByEnseignantId(Long id);

	void deleteByEtudiantId(Long id);

	void deleteByEnseignantId(Long id);
}
