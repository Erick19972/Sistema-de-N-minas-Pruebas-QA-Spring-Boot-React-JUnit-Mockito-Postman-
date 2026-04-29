package rh.api.sistema.configuracion.nomina_motor_calculo.dto;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Data;
/**
 * Objeto de transferencia de datos (DTO) que representa la configuración de una percepción
 * en el motor de nómina. Incluye información clave como identificadores, códigos, descripción,
 * fórmula, periodicidad y tipo de la percepción.
 */
@Data
@AllArgsConstructor
public class NominaMotorPercepcionDTO implements Serializable{

    private static final long serialVersionUID = 1L;

    /**
     * Identificador único de la percepción dentro del motor de nómina.
     */
    private Long id;

    /**
     * Código estatal que identifica de forma única la percepción en el catálogo local.
     */
    private String codigoEstatal;

    /**
     * Código federal que corresponde a la percepción en el catálogo nacional.
     */
    private String codigoFederal;

    /**
     * Descripción breve de la percepción, que explica su propósito o alcance.
     */
    private String descripcion;

    /**
     * Descripción de la fórmula asociada a esta percepción. Puede contener la lógica
     * en texto (por ejemplo, expresiones SpEL o referencias a variables) utilizada
     * para calcular el importe.
     */
    private String formulaDescription;

    /**
     * Indicador de si la percepción grava ISR (Impuesto Sobre la Renta). Valores típicos:
     * <ul>
     *   <li>"S" para sí grava ISR</li>
     *   <li>"N" para no grava ISR</li>
     * </ul>
     */
    private String gravaIsr;

    /**
     * Periodicidad con la que se aplica la percepción. Por ejemplo:
     * <ul>
     *   <li>"SEMANAL"</li>
     *   <li>"QUINCENAL"</li>
     *   <li>"MENSUAL"</li>
     * </ul>
     */
    private String periodicidad;

    /**
     * Tipo de percepción, que puede indicar la categoría o clasificación dentro del motor
     * de nómina. Por ejemplo, "TABULAR" para percepciones con montos fijos de tablas,
     * "CALCULADA" para aquellas que se derivan de una fórmula, etc.
     */
    private String tipo;

}
