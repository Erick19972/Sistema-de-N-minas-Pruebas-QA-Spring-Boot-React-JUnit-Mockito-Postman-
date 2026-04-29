package rh.core.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import rh.core.persistence.model.CatTipoJustificanteEntity;
 
public interface CatTipoJustificanteRepository extends JpaRepository<CatTipoJustificanteEntity, Long> {


   Optional<CatTipoJustificanteEntity> findByPrefijo(String prefijo);
   List<CatTipoJustificanteEntity> findByHabilitadoOrderByOrden(Integer habilitado);
    
}
