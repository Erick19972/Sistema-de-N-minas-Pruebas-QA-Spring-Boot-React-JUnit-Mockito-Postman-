package rh.core.persistence.repository;

 
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import rh.core.persistence.model.RegimenIssteZacEntity;

public interface RegimenIssteZacRepository extends JpaRepository<RegimenIssteZacEntity, Integer> {

    Optional<RegimenIssteZacEntity> findById(Integer id);

     Optional<RegimenIssteZacEntity> findByNombre(String nombre);
}
