package rh.core.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import rh.core.persistence.model.MotorNominaCentroTrabajoEntity;

@Repository
public interface MotorNominaCentroTrabajoRepository extends JpaRepository<MotorNominaCentroTrabajoEntity, Long> {

    Optional<MotorNominaCentroTrabajoEntity> findByClaveCct(String clave);

    List<MotorNominaCentroTrabajoEntity> findByClaveCctContains(String claveCct);

    Optional<MotorNominaCentroTrabajoEntity> findFirstByClaveCct(String claveCct);
    
}
