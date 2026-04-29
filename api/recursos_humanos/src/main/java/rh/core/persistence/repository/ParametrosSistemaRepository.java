package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import rh.core.persistence.model.ParametrosSistemaEntity;

@Repository
public interface ParametrosSistemaRepository extends JpaRepository<ParametrosSistemaEntity, Integer> {
}
