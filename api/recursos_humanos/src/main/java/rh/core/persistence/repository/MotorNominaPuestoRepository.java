package rh.core.persistence.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import rh.core.persistence.model.MotorNominaCategoriaCatEntity;
import rh.core.persistence.model.MotorNominaPuestoCatEntity;

import java.util.Optional;

@Repository
public interface MotorNominaPuestoRepository extends JpaRepository<MotorNominaPuestoCatEntity,Long> {

    Optional<MotorNominaPuestoCatEntity> findByName(String puestoVal);

    // Busca por nombre sin importar mayúsculas/minúsculas
    Optional<MotorNominaPuestoCatEntity> findByNameIgnoreCase(String name);

}
