package rh.core.persistence.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import rh.core.persistence.model.EscuelasEntity;

public interface EscuelasRepository extends JpaRepository<EscuelasEntity, Integer> {

    List<EscuelasEntity> findBySupervisionId(Integer idRegion);
}
