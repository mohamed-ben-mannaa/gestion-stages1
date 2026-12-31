package spring.stages.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import spring.stages.exception.RegleMetierException;
import spring.stages.exception.RessourceIntrouvableException;
import spring.stages.model.*;
import spring.stages.repository.*;

/** Gestion des etudiants et enseignants (avec leurs comptes de connexion). */
@Service
@Transactional
public class PersonneService {

	private final EtudiantRepository etudiants;
	private final EnseignantRepository enseignants;
	private final UtilisateurRepository utilisateurs;
	private final PasswordEncoder encoder;

	public PersonneService(EtudiantRepository etudiants, EnseignantRepository enseignants,
			UtilisateurRepository utilisateurs, PasswordEncoder encoder) {
		this.etudiants = etudiants;
		this.enseignants = enseignants;
		this.utilisateurs = utilisateurs;
		this.encoder = encoder;
	}

	public List<Etudiant> listerEtudiants() {
		return etudiants.findAll();
	}

	public List<Enseignant> listerEnseignants() {
		return enseignants.findAll();
	}

	public Etudiant etudiant(Long id) {
		return etudiants.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Etudiant introuvable"));
	}

	public Enseignant enseignant(Long id) {
		return enseignants.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Enseignant introuvable"));
	}

	public void enregistrer(Etudiant e, String motDePasse) {
		Etudiant sauve = etudiants.save(e);
		Utilisateur u = utilisateurs.findByEtudiantId(sauve.getId()).orElseGet(Utilisateur::new);
		u.setEtudiant(sauve);
		compte(u, sauve.getEmail(), motDePasse, Role.ETUDIANT);
	}

	public void enregistrer(Enseignant e, String motDePasse) {
		Enseignant sauve = enseignants.save(e);
		Utilisateur u = utilisateurs.findByEnseignantId(sauve.getId()).orElseGet(Utilisateur::new);
		u.setEnseignant(sauve);
		compte(u, sauve.getEmail(), motDePasse, Role.ENSEIGNANT);
	}

	/** Le nom d'utilisateur est l'email ; le mot de passe vide conserve l'ancien. */
	private void compte(Utilisateur u, String email, String motDePasse, Role role) {
		if (motDePasse != null && !motDePasse.isBlank()) {
			u.setPassword(encoder.encode(motDePasse));
		} else if (u.getPassword() == null) {
			throw new RegleMetierException("Le mot de passe est obligatoire pour un nouveau compte");
		}
		u.setUsername(email);
		u.setRole(role);
		utilisateurs.save(u);
	}

	public void supprimerEtudiant(Long id) {
		utilisateurs.deleteByEtudiantId(id);
		etudiants.deleteById(id);
	}

	public void supprimerEnseignant(Long id) {
		utilisateurs.deleteByEnseignantId(id);
		enseignants.deleteById(id);
	}
}
