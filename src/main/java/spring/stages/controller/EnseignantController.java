package spring.stages.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import spring.stages.exception.RegleMetierException;
import spring.stages.model.Enseignant;
import spring.stages.service.PersonneService;

@Controller
@RequestMapping("/admin/enseignants")
public class EnseignantController {

	private final PersonneService service;

	public EnseignantController(PersonneService service) {
		this.service = service;
	}

	@GetMapping
	public String liste(Model model) {
		model.addAttribute("enseignants", service.listerEnseignants());
		return "admin/enseignants";
	}

	@GetMapping("/nouveau")
	public String nouveau(Model model) {
		model.addAttribute("enseignant", new Enseignant());
		return "admin/enseignant-form";
	}

	@GetMapping("/{id}")
	public String modifier(@PathVariable Long id, Model model) {
		model.addAttribute("enseignant", service.enseignant(id));
		return "admin/enseignant-form";
	}

	@PostMapping
	public String enregistrer(@Valid @ModelAttribute("enseignant") Enseignant enseignant, BindingResult result,
			@RequestParam(required = false) String motDePasse, Model model, RedirectAttributes ra) {
		if (result.hasErrors()) {
			return "admin/enseignant-form";
		}
		try {
			service.enregistrer(enseignant, motDePasse);
		} catch (RegleMetierException e) {
			model.addAttribute("erreur", e.getMessage());
			return "admin/enseignant-form";
		}
		ra.addFlashAttribute("message", "Enregistrement reussi");
		return "redirect:/admin/enseignants";
	}

	@PostMapping("/{id}/supprimer")
	public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
		service.supprimerEnseignant(id);
		ra.addFlashAttribute("message", "Suppression reussie");
		return "redirect:/admin/enseignants";
	}
}
