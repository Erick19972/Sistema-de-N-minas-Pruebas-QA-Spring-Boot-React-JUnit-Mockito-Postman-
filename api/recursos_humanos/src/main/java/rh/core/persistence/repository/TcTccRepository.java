package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import rh.core.persistence.model.TcTccEntity;

@Repository
public interface TcTccRepository extends JpaRepository<TcTccEntity, Long> {
    
}
