package spring.stages.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import spring.stages.model.Livrable;

public record LivrableDTO(Long id, LocalDate dateDepot, @NotBlank String titre,
		@NotBlank @Pattern(regexp = "https?://.+", message = "Le lien doit commencer par http:// ou https://") String lien) {

	public static LivrableDTO de(Livrable l) {
		return new LivrableDTO(l.getId(), l.getDateDepot(), l.getTitre(), l.getLien());
	}

	public Livrable versEntite() {
		Livrable l = new Livrable();
		l.setTitre(titre);
		l.setLien(lien);
		return l;
	}
}
