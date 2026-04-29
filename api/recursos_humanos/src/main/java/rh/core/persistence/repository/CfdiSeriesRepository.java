package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
 
import rh.core.persistence.model.CfdiSeriesEntity;

import java.util.Optional;

public interface CfdiSeriesRepository extends JpaRepository<CfdiSeriesEntity, Long> {

   Optional<CfdiSeriesEntity> findByIdEmisor(Long id);

   Optional<CfdiSeriesEntity> findBySerie(String serie);


    
}
