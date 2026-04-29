package rh.api.sistema.configuracion.nomina_motor_calculo.model;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoNomina;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.ConceptoDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.NominaMotorConfigIsrDTO;

@RequiredArgsConstructor
@Getter
public class ParametrosGlobalesNomina {
    private final List<ConceptoDTO> conceptos;
    private final List<NominaMotorConfigIsrDTO> configIsrAnual;
    private final List<NominaMotorConfigIsrDTO> configIsrMensual;
    private final ConceptoDTO deduccionIsr;
    private final Integer quincena;
    private final TipoNomina tipoNomina;
    private final String conceptoEstatalSueldo;
    private final BigDecimal limitePercepcionesGravablesMensualSubsidioEmpleo;
    private final BigDecimal montoSubsidioEmpleo;
    private final BigDecimal montoUma;
    private final BigDecimal montoSalarioMinimo;
    private final Set<ConceptoDTO> conceptoNoVisibleBase;
    private final BigDecimal porcentajeDefaultIsssteZac;
    private final List<ConceptoDTO> lstConceptosPostIsrEmpleadoBase;
}

