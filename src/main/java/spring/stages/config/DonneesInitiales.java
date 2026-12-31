package spring.stages.config;

import java.time.LocalDate;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import spring.stages.model.*;
import spring.stages.repository.UtilisateurRepository;
import spring.stages.service.*;

/**
 * Comptes et donnees de demonstration, crees seulement si la base est vide.
 * A changer avant tout usage reel.
 */
@Component
@Profile("!test")
public class DonneesInitiales implements CommandLineRunner {

	private final UtilisateurRepository utilisateurs;
	private final PersonneService personnes;
	private final EntrepriseService entreprises;
	private final StageService stages;
	private final PasswordEncoder encoder;

	public DonneesInitiales(UtilisateurRepository utilisateurs, PersonneService personnes,
			EntrepriseService entreprises, StageService stages, PasswordEncoder encoder) {
		this.utilisateurs = utilisateurs;
		this.personnes = personnes;
		this.entreprises = entreprises;
		this.stages = stages;
		this.encoder = encoder;
	}

	@Override
	public void run(String... args) {
		if (utilisateurs.count() > 0) {
			return;
		}
		Utilisateur admin = new Utilisateur();
		admin.setUsername("admin");
		admin.setPassword(encoder.encode("admin123"));
		admin.setRole(Role.ADMIN);
		utilisateurs.save(admin);

		Enseignant ens = new Enseignant();
		ens.setNom("Ben Salah");
		ens.setPrenom("Sami");
		ens.setEmail("sami@iit.tn");
		ens.setSpecialite("Genie logiciel");
		personnes.enregistrer(ens, "sami123");

		Etudiant etu = new Etudiant();
		etu.setNom("Trabelsi");
		etu.setPrenom("Ali");
		etu.setEmail("ali@iit.tn");
		etu.setFiliere("Informatique");
		personnes.enregistrer(etu, "ali123");

		Entreprise ent = new Entreprise();
		ent.setNom("Sofrecom");
		ent.setAdresse("Tunis");
		ent.setSecteur("Services IT");
		entreprises.enregistrer(ent);

		Stage s = new Stage();
		s.setSujet("Application de gestion des stages");
		s.setDateDebut(LocalDate.now());
		s.setDateFin(LocalDate.now().plusMonths(3));
		s.setEtudiant(etu);
		s.setEnseignant(ens);
		s.setEntreprise(ent);
		stages.enregistrer(s);
	}
}
