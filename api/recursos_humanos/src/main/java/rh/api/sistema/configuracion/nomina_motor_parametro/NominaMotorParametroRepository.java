package rh.api.sistema.configuracion.nomina_motor_parametro;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import rh.core.persistence.model.NominaMotorParametroEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface NominaMotorParametroRepository extends JpaRepository<NominaMotorParametroEntity, Integer> {

    // Buscar por clave (ignorando mayúsculas y minúsculas) y estatus
    Optional<NominaMotorParametroEntity> findByClaveIgnoreCaseAndEstatus(String clave, Integer estatus);

    // Buscar todos los parámetros por estatus
    List<NominaMotorParametroEntity> findByEstatus(Integer estatus);
}
