package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rh.core.persistence.model.NominaClaveInternaDeduccionEntity;

import java.util.List;

public interface NominaClaveInternaDeduccionRepository extends JpaRepository<NominaClaveInternaDeduccionEntity, Integer> {

    List<NominaClaveInternaDeduccionEntity> findAllById(Long Id);

}
