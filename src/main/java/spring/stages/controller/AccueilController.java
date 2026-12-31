package spring.stages.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import spring.stages.service.StageService;

@Controller
public class AccueilController {

	private final StageService stages;

	public AccueilController(StageService stages) {
		this.stages = stages;
	}

	@GetMapping("/")
	public String accueil(Model model, Principal principal) {
		model.addAttribute("stages", stages.listerPour(principal.getName()));
		return "accueil";
	}

	@GetMapping("/login")
	public String login() {
		return "login";
	}

	@GetMapping("/admin/statistiques")
	public String statistiques(Model model) {
		model.addAttribute("stats", stages.statistiques());
		model.addAttribute("parEntreprise", stages.statistiquesParEntreprise());
		return "admin/statistiques";
	}
}
