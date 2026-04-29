package rh.core.persistence.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import rh.core.persistence.model.TipoTabuladorEntity;

@Repository
public interface TipoTabuladorRepositoryD extends JpaRepository<TipoTabuladorEntity, Long> {

    Optional<TipoTabuladorEntity> findByNombreIgnoreCase(String nombre);
}
