package spring.stages.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import spring.stages.model.Observation;
import spring.stages.model.TypeObservation;

public record ObservationDTO(Long id, LocalDate date, @NotBlank String contenu, @NotNull TypeObservation type) {

	public static ObservationDTO de(Observation o) {
		return new ObservationDTO(o.getId(), o.getDate(), o.getContenu(), o.getType());
	}

	public Observation versEntite() {
		Observation o = new Observation();
		o.setContenu(contenu);
		o.setType(type);
		return o;
	}
}
