package spring.stages.dto;

import java.time.LocalDate;

import spring.stages.model.Stage;

public record StageDTO(Long id, String sujet, LocalDate dateDebut, LocalDate dateFin, String statut, String etudiant,
		String entreprise, String enseignant, Long etudiantId, Long entrepriseId, Long enseignantId) {

	public static StageDTO de(Stage s) {
		var ens = s.getEnseignant();
		return new StageDTO(s.getId(), s.getSujet(), s.getDateDebut(), s.getDateFin(), s.getStatut().name(),
				s.getEtudiant().getNomComplet(), s.getEntreprise().getNom(), ens == null ? null : ens.getNomComplet(),
				s.getEtudiant().getId(), s.getEntreprise().getId(), ens == null ? null : ens.getId());
	}
}
