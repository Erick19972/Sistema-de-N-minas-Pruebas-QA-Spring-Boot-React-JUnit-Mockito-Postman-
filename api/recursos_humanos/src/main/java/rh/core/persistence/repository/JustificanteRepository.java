package rh.core.persistence.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import rh.core.persistence.model.Justificante;

public interface JustificanteRepository extends JpaRepository<Justificante, Long> {

    Page<Justificante> findByEmpleadoIdNumeroEmpleado(Integer idNumeroEmpleado, Pageable pageable);
}