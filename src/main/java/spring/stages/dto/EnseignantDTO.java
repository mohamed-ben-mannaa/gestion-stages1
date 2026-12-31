package spring.stages.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import spring.stages.model.Enseignant;

public record EnseignantDTO(Long id, @NotBlank String nom, @NotBlank String prenom, @NotBlank @Email String email,
		@NotBlank String specialite,
		// jamais renvoyé par l'API
		@JsonProperty(access = JsonProperty.Access.WRITE_ONLY) String motDePasse) {

	public static EnseignantDTO de(Enseignant x) {
		return new EnseignantDTO(x.getId(), x.getNom(), x.getPrenom(), x.getEmail(), x.getSpecialite(), null);
	}

	public Enseignant versEntite(Long id) {
		Enseignant x = new Enseignant();
		x.setId(id);
		x.setNom(nom);
		x.setPrenom(prenom);
		x.setEmail(email);
		x.setSpecialite(specialite);
		return x;
	}
}
