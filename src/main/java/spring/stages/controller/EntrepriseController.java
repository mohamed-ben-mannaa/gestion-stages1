package spring.stages.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import spring.stages.model.Entreprise;
import spring.stages.service.EntrepriseService;

@Controller
@RequestMapping("/admin/entreprises")
public class EntrepriseController {

	private final EntrepriseService service;

	public EntrepriseController(EntrepriseService service) {
		this.service = service;
	}

	@GetMapping
	public String liste(Model model) {
		model.addAttribute("entreprises", service.lister());
		return "admin/entreprises";
	}

	@GetMapping("/nouveau")
	public String nouveau(Model model) {
		model.addAttribute("entreprise", new Entreprise());
		return "admin/entreprise-form";
	}

	@GetMapping("/{id}")
	public String modifier(@PathVariable Long id, Model model) {
		model.addAttribute("entreprise", service.trouver(id));
		return "admin/entreprise-form";
	}

	@PostMapping
	public String enregistrer(@Valid Entreprise entreprise, BindingResult result, RedirectAttributes ra) {
		if (result.hasErrors()) {
			return "admin/entreprise-form";
		}
		service.enregistrer(entreprise);
		ra.addFlashAttribute("message", "Enregistrement reussi");
		return "redirect:/admin/entreprises";
	}

	@PostMapping("/{id}/supprimer")
	public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
		service.supprimer(id);
		ra.addFlashAttribute("message", "Suppression reussie");
		return "redirect:/admin/entreprises";
	}
}
