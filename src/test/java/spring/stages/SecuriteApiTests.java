package spring.stages;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import spring.stages.model.Enseignant;
import spring.stages.model.Entreprise;
import spring.stages.model.Etape;
import spring.stages.model.Etudiant;
import spring.stages.model.Stage;
import spring.stages.service.EntrepriseService;
import spring.stages.service.PersonneService;
import spring.stages.service.StageService;

/** Droits d'accès, validation et codes d'erreur, côté API (CSR) et côté pages (SSR). */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SecuriteApiTests {

	private static final RequestPostProcessor ADMIN = user("admin").roles("ADMIN");
	private static final RequestPostProcessor ETUDIANT = user("etu@test.tn").roles("ETUDIANT");
	private static final RequestPostProcessor ENCADRANT = user("ens@test.tn").roles("ENSEIGNANT");
	private static final RequestPostProcessor AUTRE = user("autre@test.tn").roles("ENSEIGNANT");

	@Autowired MockMvc mvc;
	@Autowired PersonneService personnes;
	@Autowired EntrepriseService entreprises;
	@Autowired StageService stages;

	private Stage stage;

	@BeforeEach
	void preparer() {
		Etudiant e = new Etudiant();
		e.setNom("A");
		e.setPrenom("B");
		e.setEmail("etu@test.tn");
		e.setFiliere("Info");
		personnes.enregistrer(e, "test-etu");
		Enseignant encadrant = enseignant("ens@test.tn");
		enseignant("autre@test.tn");
		Entreprise ent = new Entreprise();
		ent.setNom("X");
		ent.setAdresse("Tunis");
		ent.setSecteur("IT");
		entreprises.enregistrer(ent);
		stage = new Stage();
		stage.setSujet("Sujet");
		stage.setDateDebut(LocalDate.of(2027, 1, 1));
		stage.setDateFin(LocalDate.of(2027, 3, 1));
		stage.setEtudiant(e);
		stage.setEnseignant(encadrant);
		stage.setEntreprise(ent);
		stages.enregistrer(stage);
	}

	private Enseignant enseignant(String email) {
		Enseignant x = new Enseignant();
		x.setNom("N");
		x.setPrenom("P");
		x.setEmail(email);
		x.setSpecialite("Info");
		personnes.enregistrer(x, "test-ens");
		return x;
	}

	private Long etape() {
		Etape e = new Etape();
		e.setTitre("Analyse");
		e.setDescription("Besoins");
		e.setAvancement(20);
		return stages.declarerEtape(stage.getId(), e, "etu@test.tn").getId();
	}

	@Test
	void lEtudiantDeclareUneEtapeNonValidee() throws Exception {
		mvc.perform(post("/api/stages/{id}/etapes", stage.getId()).with(ETUDIANT)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"titre\":\"Analyse\",\"description\":\"Besoins\",\"avancement\":20,\"validee\":true}"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.validee").value(false));
	}

	@Test
	void seulLEncadrantValideUneEtape() throws Exception {
		Long id = etape();
		mvc.perform(put("/api/etapes/{id}/valider", id).with(ETUDIANT)).andExpect(status().isForbidden());
		mvc.perform(put("/api/etapes/{id}/valider", id).with(AUTRE)).andExpect(status().isForbidden());
		mvc.perform(put("/api/etapes/{id}/valider", id).with(ENCADRANT)).andExpect(status().isOk())
				.andExpect(jsonPath("$.validee").value(true));
	}

	@Test
	void unAutreEnseignantNeVoitPasLeStage() throws Exception {
		mvc.perform(get("/api/stages/{id}", stage.getId()).with(AUTRE)).andExpect(status().isForbidden());
		mvc.perform(get("/api/stages/{id}", stage.getId()).with(ENCADRANT)).andExpect(status().isOk());
	}

	@Test
	void saisieInvalideRenvoie400() throws Exception {
		mvc.perform(post("/api/stages/{id}/livrables", stage.getId()).with(ETUDIANT)
				.contentType(MediaType.APPLICATION_JSON).content("{\"titre\":\"Rapport\",\"lien\":\"rapport.pdf\"}"))
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.lien").exists());
		mvc.perform(post("/api/stages/{id}/etapes", stage.getId()).with(ETUDIANT)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"titre\":\"T\",\"description\":\"D\",\"avancement\":150}"))
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.avancement").exists());
	}

	@Test
	void stageInexistantRenvoie404() throws Exception {
		mvc.perform(get("/api/stages/{id}", 999999).with(ENCADRANT)).andExpect(status().isNotFound());
	}

	@Test
	void statistiquesReserveesALAdministrateur() throws Exception {
		mvc.perform(get("/api/statistiques").with(ADMIN)).andExpect(status().isOk());
		mvc.perform(get("/api/statistiques").with(ENCADRANT)).andExpect(status().isForbidden());
	}

	@Test
	void pagesSsrProtegees() throws Exception {
		mvc.perform(get("/")).andExpect(status().isFound()).andExpect(redirectedUrlPattern("**/login"));
		mvc.perform(get("/admin/etudiants").with(ETUDIANT)).andExpect(status().isForbidden());
		mvc.perform(get("/stages/{id}", stage.getId()).with(ETUDIANT)).andExpect(status().isOk())
				.andExpect(view().name("suivi"));
	}

	@Test
	void formulaireSsrExigeLeJetonCsrf() throws Exception {
		var url = "/stages/" + stage.getId() + "/etapes";
		mvc.perform(post(url).with(ETUDIANT).param("titre", "T").param("description", "D").param("avancement", "10"))
				.andExpect(status().isForbidden());
		mvc.perform(post(url).with(ETUDIANT).with(csrf()).param("titre", "T").param("description", "D")
				.param("avancement", "10")).andExpect(redirectedUrl("/stages/" + stage.getId()));
	}
}
