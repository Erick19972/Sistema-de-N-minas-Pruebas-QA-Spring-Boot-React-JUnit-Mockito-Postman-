package rh.api.sistema.configuracion.nomina_motor_calculo.conceptos;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import rh.api.sistema.configuracion.nomina_motor_calculo.dto.ConceptoDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.exception.CalcularConceptoException;
import rh.api.sistema.configuracion.nomina_motor_calculo.model.NominaContexto;
import rh.api.sistema.configuracion.nomina_motor_calculo.model.ParametrosGlobalesNomina;

/**
 * Interfaz que define el contrato para el calculo de conceptos en el contexto de nómina.
 * Implementaciones de esta interfaz deben proporcionar la lógica para calcular valores
 * basados en los conceptos disponibles de una nomina.
 */
public interface ICalcularConcepto {

    /**
     * Calcula el monto correspondiente a un concepto de nomina dado un contexto
     *
     * @param contexto El contexto de la nómina que contiene la información relevante para el cálculo.
     * @param lstConceptos Lista de objetos {@link ConceptoDTO} que representan todos los conceptos que viven en la nomina.
     * @param parametrosGlobalesNomina Objeto que encapsula parámetros globales del cálculo de la nómina
     *                                  (por ejemplo, UMA, salario mínimo, configuración por ejercicio fiscal, etc.).
     * @return El monto calculado como un {@link BigDecimal}.
     * @throws CalcularConceptoException Si ocurre un error durante el cálculo del concepto, ya sea por
     *                                   falta de información, errores en reglas o inconsistencias en los datos.
     */
     BigDecimal calcular(NominaContexto contexto,List<ConceptoDTO> lstConceptos,ParametrosGlobalesNomina parametrosGlobalesNomina) throws CalcularConceptoException;
   

    /**
     * Permite calcular el concepto inyectando variables adicionales
     *
     * @param contexto            Contexto de nómina.
     * @param lstConceptos Lista de objetos {@link ConceptoDTO} que representan todos los conceptos que viven en la nomina.
     * @param variablesAdicionales Mapa con variables adicionales a inyectar en el contexto.
     * @param parametrosGlobalesNomina Objeto que encapsula parámetros globales del cálculo de la nómina
     *                                  (por ejemplo, UMA, salario mínimo, configuración por ejercicio fiscal, etc.).
     * @return Resultado de la evaluación de la fórmula.
     * @throws CalcularConceptoException Si ocurre un error durante el cálculo del concepto, ya sea por
     *                                   falta de información, errores en reglas o inconsistencias en los datos.
     */
    BigDecimal calcular(NominaContexto contexto,List<ConceptoDTO> lstConceptos,Map<String, Object> variablesAdicionales,ParametrosGlobalesNomina parametrosGlobalesNomina)throws CalcularConceptoException;



    /**
     * Evalúa una expresión SpEL con variables adicionales y devuelve el último valor más las variables solicitadas.
     *
     * @param contexto                 Contexto de nómina.
     * @param lstConceptos             Lista de objetos {@link ConceptoDTO} que representan todos los conceptos en la nómina.
     * @param variablesAdicionales     Variables adicionales a inyectar en el contexto.
     * @param parametrosGlobalesNomina Parámetros globales de nómina (UMA, salario mínimo, tablas ISR, etc.).
     * @param varsToRetrieve           Lista con los nombres de variables que se desea recuperar.
     * @return Mapa con las variables solicitadas y el campo especial "R_LAST_VALUE".
     * @throws CalcularConceptoException Si ocurre un error durante la evaluación.
     */
    Map<String, Object> calcularConVariables(NominaContexto contexto,
                                            List<ConceptoDTO> lstConceptos,
                                            Map<String, Object> variablesAdicionales,
                                            ParametrosGlobalesNomina parametrosGlobalesNomina,
                                            List<String> varsToRetrieve) throws CalcularConceptoException;

    /**
     * Evalúa una expresión SpEL y devuelve el último valor más las variables solicitadas.
     *
     * @param contexto                 Contexto de nómina.
     * @param lstConceptos             Lista de objetos {@link ConceptoDTO} que representan todos los conceptos en la nómina.
     * @param parametrosGlobalesNomina Parámetros globales de nómina (UMA, salario mínimo, tablas ISR, etc.).
     * @param varsToRetrieve           Lista con los nombres de variables que se desea recuperar.
     * @return Mapa con las variables solicitadas y el campo especial "R_LAST_VALUE".
     * @throws CalcularConceptoException Si ocurre un error durante la evaluación.
     */
    Map<String, Object> calcularConVariables(NominaContexto contexto,
                                            List<ConceptoDTO> lstConceptos,
                                            ParametrosGlobalesNomina parametrosGlobalesNomina,
                                            List<String> varsToRetrieve) throws CalcularConceptoException;

}
