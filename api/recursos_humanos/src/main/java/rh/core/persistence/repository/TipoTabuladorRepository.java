package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import rh.core.persistence.model.TipoTabuladorEntity;

import java.util.Optional;

@Repository
public interface TipoTabuladorRepository extends JpaRepository<TipoTabuladorEntity, Integer> {

    Optional<TipoTabuladorEntity> findByNombreIgnoreCase(String nombre);
}
