package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rh.core.persistence.model.NominaTiposDeduccionEntity;

import java.util.List;

public interface NominaTiposDeduccionRepository extends JpaRepository<NominaTiposDeduccionEntity, Integer> {

    List<NominaTiposDeduccionEntity> findAllById(Long Id);

}
