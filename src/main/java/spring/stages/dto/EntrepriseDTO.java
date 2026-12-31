package spring.stages.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import spring.stages.model.Entreprise;

public record EntrepriseDTO(Long id, @NotBlank String nom, @NotBlank String adresse, @NotBlank String secteur,
		@Email String emailContact) {

	public static EntrepriseDTO de(Entreprise e) {
		return new EntrepriseDTO(e.getId(), e.getNom(), e.getAdresse(), e.getSecteur(), e.getEmailContact());
	}

	public Entreprise versEntite(Long id) {
		Entreprise e = new Entreprise();
		e.setId(id);
		e.setNom(nom);
		e.setAdresse(adresse);
		e.setSecteur(secteur);
		e.setEmailContact(emailContact);
		return e;
	}
}
