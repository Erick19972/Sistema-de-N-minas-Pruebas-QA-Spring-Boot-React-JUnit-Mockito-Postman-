package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rh.core.persistence.model.NominaClaveInternaPercepcionEntity;

import java.util.List;

public interface NominaClaveInternaPercepcionRepository extends JpaRepository<NominaClaveInternaPercepcionEntity, Integer> {

    List<NominaClaveInternaPercepcionEntity> findAllById(Long Id);

}
