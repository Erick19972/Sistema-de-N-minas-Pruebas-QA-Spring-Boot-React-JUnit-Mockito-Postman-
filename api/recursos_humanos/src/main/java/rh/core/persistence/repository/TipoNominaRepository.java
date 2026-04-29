package rh.core.persistence.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import rh.core.persistence.model.TipoNominaEntity;

// import java.util.List;

public interface TipoNominaRepository extends JpaRepository<TipoNominaEntity, Integer> {
   
     List<TipoNominaEntity> findAll();
      
     List<TipoNominaEntity> findByTipoNomina(String tipoNomina);

}
