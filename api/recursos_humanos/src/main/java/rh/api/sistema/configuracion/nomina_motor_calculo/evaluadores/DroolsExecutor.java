package rh.api.sistema.configuracion.nomina_motor_calculo.evaluadores;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.kie.api.io.ResourceType;
import org.kie.api.runtime.KieSession;
import org.kie.internal.utils.KieHelper;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.ConceptoDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.PlazaEmpleadoPuestoDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.exception.CalcularConceptoException;
import rh.api.sistema.configuracion.nomina_motor_calculo.model.NominaContexto;
import rh.api.sistema.configuracion.nomina_motor_calculo.model.ParametrosGlobalesNomina;

/**
 * Componente responsable de ejecutar reglas Drools dinámicamente en un contexto de nómina.
 * <p>
 * Este ejecutor construye un {@link KieSession} a partir de una cadena DRL proporcionada,
 * fija un global mutable para almacenar el resultado y dispara todas las reglas definidas.
 * </p>
 */
@Component
@Slf4j
public class DroolsExecutor {


    /**
     * Ejecuta la regla Drools representada como texto DRL sobre el contexto de nómina y la lista de percepciones.
     * <p>
     * Internamente:
     * <ol>
     *   <li>Crea un {@link KieHelper} y añade el contenido de la regla DRL.</li>
     *   <li>Construye un {@link KieSession} a partir del helper.</li>
     *   <li>Crea un {@link ResultadoWrapper} mutable como global para almacenar el resultado.</li>
     *   <li>Inserta el {@code contexto} en la sesión y dispara todas las reglas.</li>
     *   <li>Retorna el valor calculado en {@link ResultadoWrapper#getValor()}.</li>
     * </ol>
     * Al finalizar, siempre libera la sesión invocando {@link KieSession#dispose()}.
     * </p>
     *
     * @param regla        El contenido de la regla Drools en formato DRL. No puede ser {@code null} ni vacío.
     * @param contexto     El contexto de nómina que se inserta en la sesión (normalmente contiene percepciones y demás datos necesarios). No puede ser {@code null}.
     * @param lstConceptos La lista de percepciones DTO (puede ser usada por la regla para valores auxiliares). Puede ser {@code null} o vacía si la regla no la utiliza directamente.
     * @param parametrosGlobalesNomina Conjunto de parámetros globales utilizados por el motor de nómina, tales como UMA,
     *                                 salario mínimo, tablas ISR, factores estatales, etc. No puede ser {@code null}
     *                                 si la regla accede a ellos.
     * @return El resultado de la evaluación de la regla, contenido en el {@link ResultadoWrapper}. Nunca se retorna {@code null}: si la regla no modifica el wrapper, se obtiene {@link BigDecimal#ZERO}.
     * @throws IllegalArgumentException Si {@code regla} o {@code contexto} son {@code null} o si {@code regla} está vacía.
     * @throws RuntimeException         Si ocurre algún error al compilar o ejecutar la regla Drools.
     */
       public BigDecimal ejecutarRegla(String regla, NominaContexto contexto, List<ConceptoDTO> lstConceptos,ParametrosGlobalesNomina parametrosGlobalesNomina) throws CalcularConceptoException{

        KieHelper kieHelper = new KieHelper();
        kieHelper.addContent(regla, ResourceType.DRL);

        try (KieSession kieSession = kieHelper.build().newKieSession()) {

            /* Usar un wrapper mutable para el resultado (ResultadoWrapper),
            porque el BigDecimal es inmutable y Drools no actualiza
            referencias inmutables al usar setGlobal.
            */
            ResultadoWrapper resultado = new ResultadoWrapper();

            kieSession.setGlobal("resultado", resultado);

            kieSession.insert(contexto);

            kieSession.fireAllRules();
            

            return  resultado.getValor();
        } catch (Exception ex) {
            String contextoInfo = Optional.ofNullable(contexto)
            .map(NominaContexto::getPlaza)
            .map(PlazaEmpleadoPuestoDTO::getNumeroEmpleado)
            .map(id -> "NumeroEmpleado=" + id)
            .orElse("ContextoDesconocido");
            
            String mensaje = String.format(
                "Error al ejecutar regla Drools [%s] para el contexto [%s]. Verifica la sintaxis de la fórmula o las variables disponibles.",
                regla, contextoInfo);

            throw new CalcularConceptoException(mensaje, ex);
        }

    }


     /**
     * Ejecuta una regla Drools inyectando el contexto, la lista de conceptos y variables adicionales como facts.
     * 
     * rule "Calcular deducción con variable adicional"
     *   when
     *       $ctx: NominaContexto()
     *       $var: DroolsVariableFact(nombre == "P_TOTAL_PERCEPCIONES")
     *   then
     *       BigDecimal totalPercepciones = (BigDecimal) $var.getValor();
     *       BigDecimal resultado = totalPercepciones.multiply(new BigDecimal("0.05"));
     *       $ctx.setResultadoCalculo(resultado);
     *   end
     *
     * @param regla                String con el contenido DRL.
     * @param contexto             Contexto de nómina.
     * @param lstConceptos            Conceptos configurados globalmente.
     * @param variablesAdicionales Variables dinámicas a insertar como facts.
     * @param parametrosGlobalesNomina Conjunto de parámetros globales utilizados por el motor de nómina, tales como UMA,
     *                                 salario mínimo, tablas ISR, factores estatales, etc. No puede ser {@code null}
     *                                 si la regla accede a ellos.
     * @return Resultado de la evaluación, en BigDecimal.
     */
    public BigDecimal ejecutarRegla(String regla,NominaContexto contexto,List<ConceptoDTO> lstConceptos,Map<String, Object> variablesAdicionales,ParametrosGlobalesNomina parametrosGlobalesNomina)throws CalcularConceptoException{


        KieHelper kieHelper = new KieHelper();
        kieHelper.addContent(regla, ResourceType.DRL);

        try (KieSession kieSession = kieHelper.build().newKieSession()) {

            /* Usar un wrapper mutable para el resultado (ResultadoWrapper),
            porque el BigDecimal es inmutable y Drools no actualiza
            referencias inmutables al usar setGlobal.
            */
            ResultadoWrapper resultado = new ResultadoWrapper();
            kieSession.setGlobal("resultado", resultado);

            kieSession.insert(contexto);


            // Insertar variables adicionales como facts
            if (variablesAdicionales != null && !variablesAdicionales.isEmpty()) {
                variablesAdicionales.forEach((nombre, valor) -> {
                    kieSession.insert(new DroolsVariableFact(nombre, valor));
                    log.debug("Variable adicional insertada en Drools: {} = {}", nombre, valor);
                });
            }

            int fired = kieSession.fireAllRules();
            log.debug("Drools ejecutó {} reglas.", fired);

            kieSession.dispose();

            return  resultado.getValor();
        } catch (Exception ex) {
            String contextoInfo = Optional.ofNullable(contexto)
                .map(NominaContexto::getPlaza)
                .map(PlazaEmpleadoPuestoDTO::getNumeroEmpleado)
                .map(id -> "NumeroEmpleado=" + id)
                .orElse("ContextoDesconocido");
            
            String mensaje = String.format(
                "Error al ejecutar regla Drools [%s] para el contexto [%s]. Verifica la sintaxis de la fórmula o las variables disponibles.",
                regla, contextoInfo);

            throw new CalcularConceptoException(mensaje, ex);
        }

    }

  /**
     * Wrapper mutable para almacenar el resultado de la ejecución de una regla Drools.
     * <p>
     * Drools permite fijar objetos globales en la sesión, pero para valores inmutables
     * (como {@link BigDecimal}) se requiere un contenedor mutable que la regla pueda actualizar.
     * </p>
     */
    public static class ResultadoWrapper {

        /**
         * Valor que será actualizado por la regla Drools. Inicialmente {@link BigDecimal#ZERO}.
         */
        private BigDecimal valor = BigDecimal.ZERO;

          /**
         * Obtiene el valor actual almacenado en el wrapper.
         *
         * @return El {@link BigDecimal} con el resultado calculado por la regla.
         */
        public BigDecimal getValor() {
            return valor;
        }

        /**
         * Asigna un nuevo valor al wrapper. Usualmente invocado desde la regla Drools.
         *
         * @param valor El {@link BigDecimal} que la regla desea almacenar.
         */
        public void setValor(BigDecimal valor) {
            this.valor = valor;
        }
    }


    public static class DroolsVariableFact {

        private final String nombre;
        private final Object valor;
    
        public DroolsVariableFact(String nombre, Object valor) {
            this.nombre = nombre;
            this.valor = valor;
        }
    
        public String getNombre() {
            return nombre;
        }
    
        public Object getValor() {
            return valor;
        }
    }

}