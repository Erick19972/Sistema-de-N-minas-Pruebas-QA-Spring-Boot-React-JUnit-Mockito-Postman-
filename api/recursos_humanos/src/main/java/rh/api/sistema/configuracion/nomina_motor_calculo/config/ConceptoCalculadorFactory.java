package rh.api.sistema.configuracion.nomina_motor_calculo.config;



import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import rh.api.sistema.configuracion.nomina_motor_calculo.conceptos.DroolsCalcularConcepto;
import rh.api.sistema.configuracion.nomina_motor_calculo.conceptos.ICalcularConcepto;
import rh.api.sistema.configuracion.nomina_motor_calculo.conceptos.SpELCalcularConcepto;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoRegla;
import rh.api.sistema.configuracion.nomina_motor_calculo.evaluadores.DroolsExecutor;
import rh.api.sistema.configuracion.nomina_motor_calculo.evaluadores.SpELEvaluator;


/**
 * Factoría para la creación de instancias de {@link ICalcularConcepto} basadas en reglas definidas.
 * Esta clase permite obtener la implementación correcta según el tipo de regla asociada a un concepto de nomina.
 */
@Component
@RequiredArgsConstructor
public  class ConceptoCalculadorFactory {


    
     /**
     * Evaluador de expresiones SpEL para la ejecución de reglas basadas en Spring Expression Language.
     */
    private final SpELEvaluator spelEvaluator;
    
    /**
     * Ejecutor de reglas Drools preglaara la evaluación de reglas de negocio en un motor de inferencia.
     */
    private final DroolsExecutor droolsExecutor;
    

/**
 * Obtiene una implementación de {@link ICalcularConcepto} basada en el tipo de regla proporcionado.
 *
 * @param tipoRegla Tipo de regla a evaluar (por ejemplo, {@link TipoRegla#SPEL} o {@link TipoRegla#DROOLS}).
 * @param contenidoRegla Contenido de la regla a evaluar, ya sea una expresión SpEL o una regla Drools.
 * @return Instancia de {@link ICalcularConcepto} que encapsula la lógica de cálculo correspondiente.
 *
 * @throws IllegalArgumentException si el {@code tipoRegla} es {@code null} o no está soportado.
 */
    public ICalcularConcepto of(TipoRegla tipoRegla,String contenidoRegla) {
            return switch (tipoRegla) {
                case TipoRegla.SPEL -> new SpELCalcularConcepto(contenidoRegla, spelEvaluator);
                case TipoRegla.DROOLS  -> new DroolsCalcularConcepto(contenidoRegla, droolsExecutor);
                default -> throw new IllegalArgumentException("Regla no soportada");
            };
        }

}