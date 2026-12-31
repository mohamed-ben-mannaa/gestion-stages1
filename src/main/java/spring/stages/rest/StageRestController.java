package spring.stages.rest;

import java.security.Principal;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import spring.stages.dto.*;
import spring.stages.service.StageService;

@RestController
@RequestMapping("/api")
public class StageRestController {

	private final StageService service;

	public StageRestController(StageService service) {
		this.service = service;
	}

	@PreAuthorize("hasRole('ADMIN')")
	@PostMapping("/stages")
	@ResponseStatus(HttpStatus.CREATED)
	public StageDTO ajouter(@Valid @RequestBody StageFormDTO f) {
		return StageDTO.de(service.creer(f));
	}

	@PreAuthorize("hasRole('ADMIN')")
	@PutMapping("/stages/{id}")
	public StageDTO modifier(@PathVariable Long id, @Valid @RequestBody StageFormDTO f) {
		return StageDTO.de(service.modifier(id, f));
	}

	@PreAuthorize("hasRole('ADMIN')")
	@DeleteMapping("/stages/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void supprimer(@PathVariable Long id) {
		service.supprimer(id);
	}

	@GetMapping("/stages/{id}/reunions")
	public List<ReunionDTO> reunions(@PathVariable Long id, Principal p) {
		service.consulter(id, p.getName());
		return service.reunions(id).stream().map(ReunionDTO::de).toList();
	}

	@PreAuthorize("hasRole('ENSEIGNANT')")
	@PostMapping("/stages/{id}/reunions")
	@ResponseStatus(HttpStatus.CREATED)
	public void planifier(@PathVariable Long id, @Valid @RequestBody ReunionDTO dto, Principal p) {
		service.ajouterReunion(id, dto.versEntite(), p.getName());
	}

	@PreAuthorize("hasRole('ENSEIGNANT')")
	@DeleteMapping("/reunions/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void annuler(@PathVariable Long id, Principal p) {
		service.supprimerReunion(id, p.getName());
	}

	@GetMapping("/stages/{id}/livrables")
	public List<LivrableDTO> livrables(@PathVariable Long id, Principal p) {
		service.consulter(id, p.getName());
		return service.livrables(id).stream().map(LivrableDTO::de).toList();
	}

	@PreAuthorize("hasRole('ETUDIANT')")
	@PostMapping("/stages/{id}/livrables")
	@ResponseStatus(HttpStatus.CREATED)
	public void deposer(@PathVariable Long id, @Valid @RequestBody LivrableDTO dto, Principal p) {
		service.deposerLivrable(id, dto.versEntite(), p.getName());
	}

	@GetMapping("/me")
	public Map<String, Object> moi(Principal p) {
		var u = service.utilisateur(p.getName());
		return Map.of("username", u.getUsername(), "role", u.getRole());
	}

	@GetMapping("/stages")
	public List<StageDTO> stages(Principal p) {
		return service.listerPour(p.getName()).stream().map(StageDTO::de).toList();
	}

	@GetMapping("/stages/{id}")
	public StageDTO stage(@PathVariable Long id, Principal p) {
		return StageDTO.de(service.consulter(id, p.getName()));
	}

	@GetMapping("/stages/{id}/etapes")
	public List<EtapeDTO> etapes(@PathVariable Long id, Principal p) {
		service.consulter(id, p.getName());
		return service.etapes(id).stream().map(EtapeDTO::de).toList();
	}

	@PreAuthorize("hasRole('ETUDIANT')")
	@PostMapping("/stages/{id}/etapes")
	@ResponseStatus(HttpStatus.CREATED)
	public EtapeDTO declarer(@PathVariable Long id, @Valid @RequestBody EtapeDTO dto, Principal p) {
		return EtapeDTO.de(service.declarerEtape(id, dto.versEntite(), p.getName()));
	}

	@PreAuthorize("hasRole('ENSEIGNANT')")
	@PutMapping("/etapes/{id}/valider")
	public EtapeDTO valider(@PathVariable Long id, Principal p) {
		return EtapeDTO.de(service.validerEtape(id, p.getName()));
	}

	@GetMapping("/stages/{id}/observations")
	public List<ObservationDTO> observations(@PathVariable Long id, Principal p) {
		service.consulter(id, p.getName());
		return service.observations(id).stream().map(ObservationDTO::de).toList();
	}

	@PreAuthorize("hasRole('ENSEIGNANT')")
	@PostMapping("/stages/{id}/observations")
	@ResponseStatus(HttpStatus.CREATED)
	public ObservationDTO observer(@PathVariable Long id, @Valid @RequestBody ObservationDTO dto, Principal p) {
		return ObservationDTO.de(service.ajouterObservation(id, dto.versEntite(), p.getName()));
	}

	@GetMapping("/statistiques")
	public Map<String, Map<String, Long>> statistiques() {
		return Map.of("globales", service.statistiques(), "parEntreprise", service.statistiquesParEntreprise());
	}
}
