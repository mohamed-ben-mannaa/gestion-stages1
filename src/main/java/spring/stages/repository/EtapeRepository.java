package spring.stages.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.*;

public interface EtapeRepository extends JpaRepository<Etape, Long> {
	List<Etape> findByStageId(Long stageId);
}
