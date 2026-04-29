package rh.api.sistema.configuracion.nomina_motor_calculo.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import rh.api.sistema.configuracion.nomina_motor_calculo.domain.entity.NominaMotorConceptoReglaEntity;
/**
 * Repositorio para manejar la persistencia de la entidad {@link NominaMotorConceptoReglaEntity}.
 * <p>
 * Extiende {@link JpaRepository} para ofrecer operaciones CRUD básicas.
 * </p>
 */
@Repository
public interface NominaMotorConceptoReglaRepository extends JpaRepository<NominaMotorConceptoReglaEntity, Long> {

}