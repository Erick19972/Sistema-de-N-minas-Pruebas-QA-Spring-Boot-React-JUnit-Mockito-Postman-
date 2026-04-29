package rh.api.sistema.configuracion.nomina_motor_calculo.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoTablaIsr;
import rh.api.sistema.configuracion.nomina_motor_calculo.domain.entity.NominaMotorConfigIsrEntity;

import java.util.List;

public interface NominaMotorConfigIsrRepository extends JpaRepository<NominaMotorConfigIsrEntity, Long> {


    /**
     * Busca los tramos ISR configurados para un año fiscal y tipo de tabla específicos.
     *
     * @param anioFiscal Año fiscal a buscar.
     * @param tipoTablaIsr Tipo de tabla ISR (quincenal, mensual, anual).
     * @return Lista de tramos ISR configurados que cumplen los parámetros.
     */
    List<NominaMotorConfigIsrEntity> findByAnioFiscalAndTipoTablaIsr(Integer anioFiscal, TipoTablaIsr tipoTablaIsr);


}
