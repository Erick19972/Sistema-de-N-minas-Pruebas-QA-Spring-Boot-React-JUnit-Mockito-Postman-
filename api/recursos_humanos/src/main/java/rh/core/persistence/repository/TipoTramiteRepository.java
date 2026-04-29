package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import rh.core.persistence.model.TipoTramiteEntity;

@Repository
public interface TipoTramiteRepository extends JpaRepository<TipoTramiteEntity, Integer> {
}
