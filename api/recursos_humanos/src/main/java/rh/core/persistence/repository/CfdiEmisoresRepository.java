package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import rh.core.persistence.model.CfdiEmisoresEntity;
 
import java.util.Optional;

public interface CfdiEmisoresRepository extends JpaRepository<CfdiEmisoresEntity, Long> {

    Optional<CfdiEmisoresEntity> findTopByActivo(Boolean activo);

   Optional<CfdiEmisoresEntity> findByRfc( String rfc);


    
}
