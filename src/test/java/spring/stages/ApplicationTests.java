package spring.stages;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import spring.stages.dto.StageFormDTO;
import spring.stages.exception.RegleMetierException;
import spring.stages.model.Entreprise;
import spring.stages.model.Etudiant;
import spring.stages.model.Stage;
import spring.stages.model.StatutStage;
import spring.stages.service.EntrepriseService;
import spring.stages.service.PersonneService;
import spring.stages.service.StageService;

/** Tests de persistance, de règle métier et de sécurité sur une base H2 en mémoire. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ApplicationTests {

	@Autowired MockMvc mvc;
	@Autowired PersonneService personnes;
	@Autowired EntrepriseService entreprises;
	@Autowired StageService stages;

	private Stage stage() {
		Etudiant e = new Etudiant();
		e.setNom("A");
		e.setPrenom("B");
		e.setEmail("etu@test.tn");
		e.setFiliere("Info");
		personnes.enregistrer(e, "test-etu");
		Entreprise ent = new Entreprise();
		ent.setNom("X");
		ent.setAdresse("Tunis");
		ent.setSecteur("IT");
		entreprises.enregistrer(ent);
		Stage s = new Stage();
		s.setSujet("Sujet");
		s.setDateDebut(LocalDate.of(2027, 1, 1));
		s.setDateFin(LocalDate.of(2027, 3, 1));
		s.setEtudiant(e);
		s.setEntreprise(ent);
		return s;
	}

	@Test
	void unStageEstEnregistreEtVisibleParSonEtudiant() {
		Stage s = stages.enregistrer(stage());
		assertNotNull(s.getId());
		assertEquals(1, stages.listerPour("etu@test.tn").size());
	}

	@Test
	void dateDeFinAvantDebutRefusee() {
		Stage s = stage();
		s.setDateFin(LocalDate.of(2026, 1, 1));
		assertThrows(RegleMetierException.class, () -> stages.enregistrer(s));
	}

	@Test
	void unStageEstCreePuisModifieDepuisLeFormulaireDeLApi() {
		Stage base = stage();
		Long etudiant = base.getEtudiant().getId();
		Long entreprise = base.getEntreprise().getId();
		Stage cree = stages.creer(new StageFormDTO("Avant", base.getDateDebut(), base.getDateFin(),
				StatutStage.EN_COURS, etudiant, entreprise, null));
		stages.modifier(cree.getId(), new StageFormDTO("Apres", base.getDateDebut(), base.getDateFin(),
				StatutStage.TERMINE, etudiant, entreprise, null));
		assertEquals(1, stages.listerPour("etu@test.tn").size());
		assertEquals("Apres", stages.trouver(cree.getId()).getSujet());
		assertEquals(StatutStage.TERMINE, stages.trouver(cree.getId()).getStatut());
	}

	@Test
	void modifierUnEtudiantConserveSonCompteEtSonMotDePasse() throws Exception {
		Etudiant e = stage().getEtudiant();
		Long compte = stages.utilisateur("etu@test.tn").getId();
		e.setEmail("nouveau@test.tn");
		personnes.enregistrer(e, "");
		assertEquals(compte, stages.utilisateur("nouveau@test.tn").getId());
		mvc.perform(get("/api/stages").with(httpBasic("nouveau@test.tn", "test-etu"))).andExpect(status().isOk());
	}

	@Test
	void apiProtegee() throws Exception {
		stage();
		mvc.perform(get("/api/stages")).andExpect(status().isUnauthorized());
		mvc.perform(get("/api/stages").with(httpBasic("etu@test.tn", "test-etu"))).andExpect(status().isOk());
		mvc.perform(get("/api/entreprises").with(httpBasic("etu@test.tn", "test-etu")))
				.andExpect(status().isForbidden());
	}
}
