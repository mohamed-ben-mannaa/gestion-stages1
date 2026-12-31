package spring.stages.rest;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import spring.stages.dto.EntrepriseDTO;
import spring.stages.service.EntrepriseService;

@RestController
@RequestMapping("/api/entreprises")
public class EntrepriseRestController {

	private final EntrepriseService service;

	public EntrepriseRestController(EntrepriseService service) {
		this.service = service;
	}

	@GetMapping
	public List<EntrepriseDTO> lister() {
		return service.lister().stream().map(EntrepriseDTO::de).toList();
	}

	@GetMapping("/{id}")
	public EntrepriseDTO trouver(@PathVariable Long id) {
		return EntrepriseDTO.de(service.trouver(id));
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public EntrepriseDTO ajouter(@Valid @RequestBody EntrepriseDTO dto) {
		return EntrepriseDTO.de(service.enregistrer(dto.versEntite(null)));
	}

	@PutMapping("/{id}")
	public EntrepriseDTO modifier(@PathVariable Long id, @Valid @RequestBody EntrepriseDTO dto) {
		service.trouver(id);
		return EntrepriseDTO.de(service.enregistrer(dto.versEntite(id)));
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void supprimer(@PathVariable Long id) {
		service.supprimer(id);
	}
}
