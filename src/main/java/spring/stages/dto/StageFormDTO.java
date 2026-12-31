package spring.stages.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import spring.stages.model.StatutStage;

public record StageFormDTO(@NotBlank String sujet, @NotNull LocalDate dateDebut, @NotNull LocalDate dateFin,
		@NotNull StatutStage statut, @NotNull Long etudiantId, @NotNull Long entrepriseId, Long enseignantId) {
}
