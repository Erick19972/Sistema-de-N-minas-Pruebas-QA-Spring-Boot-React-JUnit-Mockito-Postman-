package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rh.core.persistence.model.TipoMovimientoFupEntity;

import java.util.List;

public interface TipoMovimientoFupRepository extends JpaRepository<TipoMovimientoFupEntity, Integer> {

    List<TipoMovimientoFupEntity> findAllByFupId(Long fupId);

}
