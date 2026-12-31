package spring.stages.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import spring.stages.exception.RegleMetierException;
import spring.stages.model.Etudiant;
import spring.stages.service.PersonneService;

@Controller
@RequestMapping("/admin/etudiants")
public class EtudiantController {

	private final PersonneService service;

	public EtudiantController(PersonneService service) {
		this.service = service;
	}

	@GetMapping
	public String liste(Model model) {
		model.addAttribute("etudiants", service.listerEtudiants());
		return "admin/etudiants";
	}

	@GetMapping("/nouveau")
	public String nouveau(Model model) {
		model.addAttribute("etudiant", new Etudiant());
		return "admin/etudiant-form";
	}

	@GetMapping("/{id}")
	public String modifier(@PathVariable Long id, Model model) {
		model.addAttribute("etudiant", service.etudiant(id));
		return "admin/etudiant-form";
	}

	@PostMapping
	public String enregistrer(@Valid @ModelAttribute("etudiant") Etudiant etudiant, BindingResult result,
			@RequestParam(required = false) String motDePasse, Model model, RedirectAttributes ra) {
		if (result.hasErrors()) {
			return "admin/etudiant-form";
		}
		try {
			service.enregistrer(etudiant, motDePasse);
		} catch (RegleMetierException e) {
			model.addAttribute("erreur", e.getMessage());
			return "admin/etudiant-form";
		}
		ra.addFlashAttribute("message", "Enregistrement reussi");
		return "redirect:/admin/etudiants";
	}

	@PostMapping("/{id}/supprimer")
	public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
		service.supprimerEtudiant(id);
		ra.addFlashAttribute("message", "Suppression reussie");
		return "redirect:/admin/etudiants";
	}
}
