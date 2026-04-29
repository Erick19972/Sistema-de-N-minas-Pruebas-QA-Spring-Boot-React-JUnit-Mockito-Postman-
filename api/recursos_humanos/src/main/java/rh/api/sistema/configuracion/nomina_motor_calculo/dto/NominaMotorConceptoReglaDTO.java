package rh.api.sistema.configuracion.nomina_motor_calculo.dto;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Data;
/**
 * Objeto de transferencia de datos (DTO) que representa la regla asociada a un concepto
 * de nómina o cálculo. Contiene información básica del identificador, el código del
 * concepto, descripción, tipo de regla y el contenido textual de la regla.
 */
@Data
@AllArgsConstructor
public class NominaMotorConceptoReglaDTO implements Serializable{
    
    private static final long serialVersionUID = 1L;

    /**
     * Identificador único de la regla en el sistema.
     */
    private Long id;


    /**
     * Tipo de la regla: indica el lenguaje o motor de evaluación.
     * Por ejemplo, puede ser "SPEL" para Spring Expression Language o "DROOLS" para reglas
     * definidas en el motor de Drools.
     */
    private String tipoRegla;

    /**
     * Contenido textual de la regla. En formato plano, puede incluir expresiones SpEL,
     * fragmentos de código Drools u otro script que se evaluará dinámicamente.
     */
    private String contenidoRegla;


}
