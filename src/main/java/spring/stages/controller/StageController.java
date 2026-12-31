package spring.stages.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import spring.stages.exception.RegleMetierException;
import spring.stages.model.Stage;
import spring.stages.model.StatutStage;
import spring.stages.service.*;

/** Creation des stages et affectation d'un enseignant a un etudiant. */
@Controller
@RequestMapping("/admin/stages")
public class StageController {

	private final StageService stages;
	private final PersonneService personnes;
	private final EntrepriseService entreprises;

	public StageController(StageService stages, PersonneService personnes, EntrepriseService entreprises) {
		this.stages = stages;
		this.personnes = personnes;
		this.entreprises = entreprises;
	}

	@GetMapping("/nouveau")
	public String nouveau(Model model) {
		return formulaire(model, new Stage());
	}

	@GetMapping("/{id}")
	public String modifier(@PathVariable Long id, Model model) {
		return formulaire(model, stages.trouver(id));
	}

	private String formulaire(Model model, Stage stage) {
		model.addAttribute("stage", stage);
		listes(model);
		return "admin/stage-form";
	}

	private void listes(Model model) {
		model.addAttribute("etudiants", personnes.listerEtudiants());
		model.addAttribute("enseignants", personnes.listerEnseignants());
		model.addAttribute("entreprises", entreprises.lister());
		model.addAttribute("statuts", StatutStage.values());
	}

	@PostMapping
	public String enregistrer(@Valid Stage stage, BindingResult result, Model model, RedirectAttributes ra) {
		if (result.hasErrors()) {
			listes(model);
			return "admin/stage-form";
		}
		try {
			stages.enregistrer(stage);
		} catch (RegleMetierException e) {
			model.addAttribute("erreur", e.getMessage());
			listes(model);
			return "admin/stage-form";
		}
		ra.addFlashAttribute("message", "Stage enregistre");
		return "redirect:/";
	}

	@PostMapping("/{id}/supprimer")
	public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
		stages.supprimer(id);
		ra.addFlashAttribute("message", "Stage supprime");
		return "redirect:/";
	}
}
