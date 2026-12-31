package spring.stages.repository;


import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.*;

public interface EntrepriseRepository extends JpaRepository<Entreprise, Long> {

}
