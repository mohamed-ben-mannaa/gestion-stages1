package spring.stages.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

@ControllerAdvice(basePackages = "spring.stages.controller")
public class GestionErreursWeb {

	@ExceptionHandler(RessourceIntrouvableException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	public String introuvable(RessourceIntrouvableException e, Model model) {
		model.addAttribute("erreur", e.getMessage());
		return "erreur";
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	@ResponseStatus(HttpStatus.CONFLICT)
	public String conflit(Model model) {
		model.addAttribute("erreur",
				"Operation impossible : email deja utilise, ou element encore lie a un stage.");
		return "erreur";
	}
}
