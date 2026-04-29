package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import rh.core.persistence.model.EvaluacionEntity;

@Repository
public interface EvaluacionRepository extends JpaRepository<EvaluacionEntity, Long> {
}
