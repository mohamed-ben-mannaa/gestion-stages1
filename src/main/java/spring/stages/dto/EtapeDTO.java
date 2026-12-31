package spring.stages.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import spring.stages.model.Etape;

public record EtapeDTO(Long id, LocalDate date, @NotBlank String titre, @NotBlank String description,
		@Min(0) @Max(100) int avancement, boolean validee) {

	public static EtapeDTO de(Etape e) {
		return new EtapeDTO(e.getId(), e.getDate(), e.getTitre(), e.getDescription(), e.getAvancement(),
				e.isValidee());
	}

	public Etape versEntite() {
		Etape e = new Etape();
		e.setTitre(titre);
		e.setDescription(description);
		e.setAvancement(avancement);
		return e;
	}
}
