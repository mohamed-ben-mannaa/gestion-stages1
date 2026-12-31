package spring.stages.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.*;

public interface ReunionRepository extends JpaRepository<Reunion, Long> {
	List<Reunion> findByStageId(Long stageId);
}
