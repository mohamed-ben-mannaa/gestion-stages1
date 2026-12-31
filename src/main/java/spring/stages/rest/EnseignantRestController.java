package spring.stages.rest;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import spring.stages.dto.EnseignantDTO;
import spring.stages.model.Enseignant;
import spring.stages.service.PersonneService;

@RestController
@RequestMapping("/api/enseignants")
public class EnseignantRestController {

	private final PersonneService service;

	public EnseignantRestController(PersonneService service) {
		this.service = service;
	}

	@GetMapping
	public List<EnseignantDTO> lister() {
		return service.listerEnseignants().stream().map(EnseignantDTO::de).toList();
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public EnseignantDTO ajouter(@Valid @RequestBody EnseignantDTO dto) {
		Enseignant x = dto.versEntite(null);
		service.enregistrer(x, dto.motDePasse());
		return EnseignantDTO.de(x);
	}

	@PutMapping("/{id}")
	public EnseignantDTO modifier(@PathVariable Long id, @Valid @RequestBody EnseignantDTO dto) {
		service.enseignant(id);
		Enseignant x = dto.versEntite(id);
		service.enregistrer(x, dto.motDePasse());
		return EnseignantDTO.de(x);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void supprimer(@PathVariable Long id) {
		service.supprimerEnseignant(id);
	}
}
