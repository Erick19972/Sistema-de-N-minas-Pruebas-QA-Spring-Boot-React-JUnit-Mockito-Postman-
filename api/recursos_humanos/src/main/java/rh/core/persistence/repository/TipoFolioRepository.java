package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import rh.core.persistence.model.TipoFolioEntity;

import java.util.Optional;

public interface TipoFolioRepository extends JpaRepository<TipoFolioEntity, Long> {
    // Ignora mayúsculas y minúsculas
   Optional<TipoFolioEntity> findByDescripcionIgnoreCase(String descripcion);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<TipoFolioEntity> findWithLockingById(Long id);
}
