package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import rh.core.persistence.model.NominaMotorTipoPlaza;


@Repository
public interface NominaMotorTipoPlazaRepository extends JpaRepository<NominaMotorTipoPlaza, Long> {
}
