package rh.api.sistema.configuracion.nomina_motor_calculo.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;



import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.ConceptoDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.PlazaEmpleadoPuestoDTO;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResultadoNomina {

    private String jobId;
    private String subJobId;
    private PlazaEmpleadoPuestoDTO plaza;

    private List<ConceptoDTO> percepciones = new ArrayList<>();
    private List<ConceptoDTO> percepcionesSinPlan = new ArrayList<>();
    private List<ConceptoDTO> percepcionesPiramidalMensual = new ArrayList<>();//TODO Eliminar
    private List<ConceptoDTO> deducciones = new ArrayList<>();
    private List<ConceptoDTO> percepcionesNoVisiblesRecibo = new ArrayList<>();
    private List<ConceptoDTO> percepcionesIsrPersonalizado = new ArrayList<>();
    
    private BigDecimal totalPercepciones = BigDecimal.ZERO;
    private BigDecimal totalDeducciones = BigDecimal.ZERO;
    private BigDecimal neto = BigDecimal.ZERO;
    private String traceLog;
}
