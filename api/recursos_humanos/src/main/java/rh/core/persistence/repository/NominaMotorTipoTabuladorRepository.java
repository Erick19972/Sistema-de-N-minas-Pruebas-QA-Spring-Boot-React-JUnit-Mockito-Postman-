package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import rh.core.persistence.model.NominaMotorTipoTabuladorEntity;

import java.util.List;
import java.util.Optional;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Repository
public interface NominaMotorTipoTabuladorRepository extends JpaRepository<NominaMotorTipoTabuladorEntity, Integer> {

    /**
     * Busca un tipo de tabulador por nombre
     */
    Optional<NominaMotorTipoTabuladorEntity> findByNombreIgnoreCase(String nombre);

    /**
     * Lista todos los tipos de tabulador de un tipo específico.
     */
    List<NominaMotorTipoTabuladorEntity> findByTipoId(Integer tipoId);

    /**
     * Lista todos los tipos de tabulador según su estado (activo/inactivo).
     */
    List<NominaMotorTipoTabuladorEntity> findByIsActivo(Boolean isActivo);

    NominaMotorTipoTabuladorEntity findByIsActualTrue();

     Page<NominaMotorTipoTabuladorEntity> findByTipoId(Integer tipoId, Pageable pageable);

}
