package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rh.core.persistence.model.NominaTiposRegimenEntity;

import java.util.List;

public interface NominaTiposRegimenRepository extends JpaRepository<NominaTiposRegimenEntity, Integer> {

    List<NominaTiposRegimenEntity> findAllById(Long Id);

}
