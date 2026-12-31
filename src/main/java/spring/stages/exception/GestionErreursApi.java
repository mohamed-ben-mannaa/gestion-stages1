package spring.stages.exception;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(basePackages = "spring.stages.rest")
public class GestionErreursApi {

	@ExceptionHandler(RessourceIntrouvableException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	public Map<String, String> introuvable(RessourceIntrouvableException e) {
		return Map.of("erreur", e.getMessage());
	}

	@ExceptionHandler(RegleMetierException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public Map<String, String> regle(RegleMetierException e) {
		return Map.of("erreur", e.getMessage());
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public Map<String, String> validation(MethodArgumentNotValidException e) {
		Map<String, String> erreurs = new LinkedHashMap<>();
		e.getFieldErrors().forEach(f -> erreurs.put(f.getField(), f.getDefaultMessage()));
		return erreurs;
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	@ResponseStatus(HttpStatus.CONFLICT)
	public Map<String, String> conflit() {
		return Map.of("erreur", "Element encore utilise ou valeur en double");
	}
}
