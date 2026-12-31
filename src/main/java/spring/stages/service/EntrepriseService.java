package spring.stages.service;

import java.util.List;

import org.springframework.stereotype.Service;

import spring.stages.exception.RessourceIntrouvableException;
import spring.stages.model.Entreprise;
import spring.stages.repository.EntrepriseRepository;

@Service
public class EntrepriseService {

	private final EntrepriseRepository repository;

	public EntrepriseService(EntrepriseRepository repository) {
		this.repository = repository;
	}

	public List<Entreprise> lister() {
		return repository.findAll();
	}

	public Entreprise trouver(Long id) {
		return repository.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Entreprise introuvable"));
	}

	public Entreprise enregistrer(Entreprise e) {
		return repository.save(e);
	}

	public void supprimer(Long id) {
		repository.delete(trouver(id));
	}
}
