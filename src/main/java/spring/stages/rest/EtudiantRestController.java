package spring.stages.rest;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import spring.stages.dto.EtudiantDTO;
import spring.stages.model.Etudiant;
import spring.stages.service.PersonneService;

@RestController
@RequestMapping("/api/etudiants")
public class EtudiantRestController {

	private final PersonneService service;

	public EtudiantRestController(PersonneService service) {
		this.service = service;
	}

	@GetMapping
	public List<EtudiantDTO> lister() {
		return service.listerEtudiants().stream().map(EtudiantDTO::de).toList();
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public EtudiantDTO ajouter(@Valid @RequestBody EtudiantDTO dto) {
		Etudiant x = dto.versEntite(null);
		service.enregistrer(x, dto.motDePasse());
		return EtudiantDTO.de(x);
	}

	@PutMapping("/{id}")
	public EtudiantDTO modifier(@PathVariable Long id, @Valid @RequestBody EtudiantDTO dto) {
		service.etudiant(id);
		Etudiant x = dto.versEntite(id);
		service.enregistrer(x, dto.motDePasse());
		return EtudiantDTO.de(x);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void supprimer(@PathVariable Long id) {
		service.supprimerEtudiant(id);
	}
}
