package rh.core.persistence.repository;



import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import rh.core.persistence.model.MotorNominaCategoriaCatEntity;

import java.util.Optional;

@Repository
public interface MotorNominaCategoryRepository extends JpaRepository<MotorNominaCategoriaCatEntity,Long> {
    public Optional<MotorNominaCategoriaCatEntity> findByName( String categoriaVal);

    // Busca por nombre sin importar mayúsculas/minúsculas
    Optional<MotorNominaCategoriaCatEntity> findByNameIgnoreCase(String name);

}
