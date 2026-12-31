package spring.stages.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import spring.stages.model.Etudiant;

public record EtudiantDTO(Long id, @NotBlank String nom, @NotBlank String prenom, @NotBlank @Email String email,
		@NotBlank String filiere,
		// jamais renvoyé par l'API
		@JsonProperty(access = JsonProperty.Access.WRITE_ONLY) String motDePasse) {

	public static EtudiantDTO de(Etudiant x) {
		return new EtudiantDTO(x.getId(), x.getNom(), x.getPrenom(), x.getEmail(), x.getFiliere(), null);
	}

	public Etudiant versEntite(Long id) {
		Etudiant x = new Etudiant();
		x.setId(id);
		x.setNom(nom);
		x.setPrenom(prenom);
		x.setEmail(email);
		x.setFiliere(filiere);
		return x;
	}
}
