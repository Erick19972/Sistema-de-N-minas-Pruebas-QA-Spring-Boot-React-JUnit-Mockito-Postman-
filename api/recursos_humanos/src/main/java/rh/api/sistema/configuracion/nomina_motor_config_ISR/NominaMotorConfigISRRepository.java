package rh.api.sistema.configuracion.nomina_motor_config_ISR;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import rh.core.persistence.model.NominaMotorConfigISREntity;

public interface NominaMotorConfigISRRepository extends JpaRepository<NominaMotorConfigISREntity, Integer> {
    
    List<NominaMotorConfigISREntity> findByAnioFiscalAndTipoTablaIsrOrderByLimiteInferior(
        Integer anioFiscal,
        Integer tipoTablaIsr
    );
}
