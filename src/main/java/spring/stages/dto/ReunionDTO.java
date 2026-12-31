package spring.stages.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import spring.stages.model.Reunion;

public record ReunionDTO(Long id, @NotNull LocalDate date, @NotBlank String objet, String compteRendu) {

	public static ReunionDTO de(Reunion r) {
		return new ReunionDTO(r.getId(), r.getDate(), r.getObjet(), r.getCompteRendu());
	}

	public Reunion versEntite() {
		Reunion r = new Reunion();
		r.setDate(date);
		r.setObjet(objet);
		r.setCompteRendu(compteRendu);
		return r;
	}
}
