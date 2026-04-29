package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import rh.core.persistence.model.CodigoNombramientoEntity;

public interface  CodigoNombramientoRepository extends JpaRepository<CodigoNombramientoEntity, Integer> {
    
}
