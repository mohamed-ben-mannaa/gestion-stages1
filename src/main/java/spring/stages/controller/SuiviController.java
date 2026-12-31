package spring.stages.controller;

import java.security.Principal;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import spring.stages.model.*;
import spring.stages.service.StageService;

/** Page de suivi d'un stage, commune aux trois roles. */
@Controller
public class SuiviController {

	private final StageService service;

	public SuiviController(StageService service) {
		this.service = service;
	}

	@GetMapping("/stages/{id}")
	public String suivi(@PathVariable Long id, Model model, Principal p) {
		model.addAttribute("stage", service.consulter(id, p.getName()));
		model.addAttribute("reunions", service.reunions(id));
		model.addAttribute("observations", service.observations(id));
		model.addAttribute("etapes", service.etapes(id));
		model.addAttribute("livrables", service.livrables(id));
		model.addAttribute("types", TypeObservation.values());
		return "suivi";
	}

	@PreAuthorize("hasRole('ENSEIGNANT')")
	@PostMapping("/stages/{id}/reunions")
	public String reunion(@PathVariable Long id, @Valid Reunion reunion, BindingResult result, Principal p,
			RedirectAttributes ra) {
		if (!erreurs(result, ra)) {
			service.ajouterReunion(id, reunion, p.getName());
		}
		return "redirect:/stages/" + id;
	}

	@PreAuthorize("hasRole('ENSEIGNANT')")
	@PostMapping("/stages/{id}/reunions/{reunionId}/supprimer")
	public String supprimerReunion(@PathVariable Long id, @PathVariable Long reunionId, Principal p) {
		service.supprimerReunion(reunionId, p.getName());
		return "redirect:/stages/" + id;
	}

	@PreAuthorize("hasRole('ENSEIGNANT')")
	@PostMapping("/stages/{id}/observations")
	public String observation(@PathVariable Long id, @Valid Observation observation, BindingResult result,
			Principal p, RedirectAttributes ra) {
		if (!erreurs(result, ra)) {
			service.ajouterObservation(id, observation, p.getName());
		}
		return "redirect:/stages/" + id;
	}

	@PreAuthorize("hasRole('ENSEIGNANT')")
	@PostMapping("/stages/{id}/etapes/{etapeId}/valider")
	public String valider(@PathVariable Long id, @PathVariable Long etapeId, Principal p) {
		service.validerEtape(etapeId, p.getName());
		return "redirect:/stages/" + id;
	}

	@PreAuthorize("hasRole('ETUDIANT')")
	@PostMapping("/stages/{id}/etapes")
	public String etape(@PathVariable Long id, @Valid Etape etape, BindingResult result, Principal p,
			RedirectAttributes ra) {
		if (!erreurs(result, ra)) {
			service.declarerEtape(id, etape, p.getName());
		}
		return "redirect:/stages/" + id;
	}

	@PreAuthorize("hasRole('ETUDIANT')")
	@PostMapping("/stages/{id}/livrables")
	public String livrable(@PathVariable Long id, @Valid Livrable livrable, BindingResult result, Principal p,
			RedirectAttributes ra) {
		if (!erreurs(result, ra)) {
			service.deposerLivrable(id, livrable, p.getName());
		}
		return "redirect:/stages/" + id;
	}

	private boolean erreurs(BindingResult result, RedirectAttributes ra) {
		if (result.hasErrors()) {
			ra.addFlashAttribute("erreur", result.getFieldErrors().stream()
					.map(e -> e.getField() + " : " + e.getDefaultMessage()).reduce((a, b) -> a + " ; " + b).orElse(""));
		}
		return result.hasErrors();
	}
}
