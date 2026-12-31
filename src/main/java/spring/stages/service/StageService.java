package spring.stages.service;

import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import spring.stages.dto.StageFormDTO;
import spring.stages.exception.RegleMetierException;
import spring.stages.exception.RessourceIntrouvableException;
import spring.stages.model.*;
import spring.stages.repository.*;

/** Stages, suivi (reunions, observations, etapes, livrables) et statistiques. */
@Service
@Transactional
public class StageService {

	private final StageRepository stages;
	private final ReunionRepository reunions;
	private final ObservationRepository observations;
	private final EtapeRepository etapes;
	private final LivrableRepository livrables;
	private final UtilisateurRepository utilisateurs;
	private final PersonneService personnes;
	private final EntrepriseService entreprises;

	public StageService(StageRepository stages, ReunionRepository reunions, ObservationRepository observations,
			EtapeRepository etapes, LivrableRepository livrables, UtilisateurRepository utilisateurs,
			PersonneService personnes, EntrepriseService entreprises) {
		this.stages = stages;
		this.reunions = reunions;
		this.observations = observations;
		this.etapes = etapes;
		this.livrables = livrables;
		this.utilisateurs = utilisateurs;
		this.personnes = personnes;
		this.entreprises = entreprises;
	}

	public Utilisateur utilisateur(String username) {
		return utilisateurs.findByUsername(username)
				.orElseThrow(() -> new RessourceIntrouvableException("Utilisateur introuvable"));
	}

	/** Admin : tous les stages ; enseignant : ses etudiants ; etudiant : son stage. */
	public List<Stage> listerPour(String username) {
		Utilisateur u = utilisateur(username);
		return switch (u.getRole()) {
		case ADMIN -> stages.findAll();
		case ENSEIGNANT -> stages.findByEnseignantId(u.getEnseignant().getId());
		case ETUDIANT -> stages.findByEtudiantId(u.getEtudiant().getId());
		};
	}

	/** Retourne le stage seulement si l'utilisateur a le droit de le voir. */
	public Stage consulter(Long id, String username) {
		Stage s = trouver(id);
		Utilisateur u = utilisateur(username);
		boolean autorise = u.getRole() == Role.ADMIN
				|| (u.getRole() == Role.ENSEIGNANT && s.getEnseignant() != null
						&& s.getEnseignant().getId().equals(u.getEnseignant().getId()))
				|| (u.getRole() == Role.ETUDIANT && s.getEtudiant().getId().equals(u.getEtudiant().getId()));
		if (!autorise) {
			throw new AccessDeniedException("Ce stage ne vous concerne pas");
		}
		return s;
	}

	public Stage trouver(Long id) {
		return stages.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Stage introuvable"));
	}

	public Stage creer(StageFormDTO f) {
		return remplir(new Stage(), f);
	}

	public Stage modifier(Long id, StageFormDTO f) {
		return remplir(trouver(id), f);
	}

	/** Reporte le formulaire de l'API sur le stage, puis applique les regles metier. */
	private Stage remplir(Stage s, StageFormDTO f) {
		s.setSujet(f.sujet());
		s.setDateDebut(f.dateDebut());
		s.setDateFin(f.dateFin());
		s.setStatut(f.statut());
		s.setEtudiant(personnes.etudiant(f.etudiantId()));
		s.setEntreprise(entreprises.trouver(f.entrepriseId()));
		s.setEnseignant(f.enseignantId() == null ? null : personnes.enseignant(f.enseignantId()));
		return enregistrer(s);
	}

	public Stage enregistrer(Stage s) {
		if (s.getDateFin().isBefore(s.getDateDebut())) {
			throw new RegleMetierException("La date de fin doit suivre la date de debut");
		}
		return stages.save(s);
	}

	public void supprimer(Long id) {
		reunions.deleteAll(reunions.findByStageId(id));
		observations.deleteAll(observations.findByStageId(id));
		etapes.deleteAll(etapes.findByStageId(id));
		livrables.deleteAll(livrables.findByStageId(id));
		stages.delete(trouver(id));
	}

	public List<Reunion> reunions(Long stageId) {
		return reunions.findByStageId(stageId);
	}

	public List<Observation> observations(Long stageId) {
		return observations.findByStageId(stageId);
	}

	public List<Etape> etapes(Long stageId) {
		return etapes.findByStageId(stageId);
	}

	public List<Livrable> livrables(Long stageId) {
		return livrables.findByStageId(stageId);
	}

	// Les "setId(null)" empechent un client de modifier un element existant via un formulaire d'ajout
	public void ajouterReunion(Long stageId, Reunion r, String username) {
		r.setStage(consulter(stageId, username));
		r.setId(null);
		reunions.save(r);
	}

	public void supprimerReunion(Long id, String username) {
		Reunion r = reunions.findById(id)
				.orElseThrow(() -> new RessourceIntrouvableException("Reunion introuvable"));
		consulter(r.getStage().getId(), username);
		reunions.delete(r);
	}

	public Observation ajouterObservation(Long stageId, Observation o, String username) {
		o.setStage(consulter(stageId, username));
		o.setId(null);
		return observations.save(o);
	}

	public Etape declarerEtape(Long stageId, Etape e, String username) {
		e.setStage(consulter(stageId, username));
		e.setId(null);
		e.setValidee(false);
		return etapes.save(e);
	}

	public Etape validerEtape(Long etapeId, String username) {
		Etape e = etapes.findById(etapeId)
				.orElseThrow(() -> new RessourceIntrouvableException("Etape introuvable"));
		consulter(e.getStage().getId(), username);
		e.setValidee(true);
		return e;
	}

	public void deposerLivrable(Long stageId, Livrable l, String username) {
		l.setStage(consulter(stageId, username));
		l.setId(null);
		livrables.save(l);
	}

	public Map<String, Long> statistiques() {
		Map<String, Long> m = new LinkedHashMap<>();
		m.put("Total des stages", stages.count());
		for (StatutStage st : StatutStage.values()) {
			m.put("Stages " + st, stages.countByStatut(st));
		}
		m.put("Stages sans encadrant", stages.countByEnseignantIsNull());
		return m;
	}

	public Map<String, Long> statistiquesParEntreprise() {
		Map<String, Long> m = new LinkedHashMap<>();
		stages.compterParEntreprise().forEach(l -> m.put((String) l[0], (Long) l[1]));
		return m;
	}
}
