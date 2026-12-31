package spring.stages.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.*;

public interface ObservationRepository extends JpaRepository<Observation, Long> {
	List<Observation> findByStageId(Long stageId);
}
