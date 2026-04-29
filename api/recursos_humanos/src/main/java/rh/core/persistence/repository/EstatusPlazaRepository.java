package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import rh.core.persistence.model.EstatusPlazaEntity;

@Repository
public interface EstatusPlazaRepository extends JpaRepository<EstatusPlazaEntity, Long> {
}
