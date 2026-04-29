package rh.core.persistence.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import rh.core.persistence.model.InfoSincroniacionRelojChecador;

import java.time.LocalDateTime;

public interface InfoSincroniacionRelojChecadorRepository
        extends JpaRepository<InfoSincroniacionRelojChecador, Long> {

    Page<InfoSincroniacionRelojChecador> findByFechaSincronizacionBetween(
            LocalDateTime desde, LocalDateTime hasta, Pageable pageable
    );
}
