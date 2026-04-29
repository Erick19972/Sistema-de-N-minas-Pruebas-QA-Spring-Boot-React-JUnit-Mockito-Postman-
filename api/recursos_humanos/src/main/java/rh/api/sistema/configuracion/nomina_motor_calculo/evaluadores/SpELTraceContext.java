package rh.api.sistema.configuracion.nomina_motor_calculo.evaluadores;
import lombok.extern.slf4j.Slf4j;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.SpELVariables;

import java.math.BigDecimal;
import java.util.Set;

import org.springframework.expression.spel.support.StandardEvaluationContext;
@Slf4j
public class SpELTraceContext extends StandardEvaluationContext {

    private static final Set<String> VARIABLES_EXCLUIDAS = Set.of(
        SpELVariables.P_TABLA_ISR_MENSUAL,
        SpELVariables.P_TABLA_ISR_ANUAL
    );
    
    @Override
    public Object lookupVariable(String name) {
        Object value = super.lookupVariable(name);
        if (SpELTrace.isEnabled() && !VARIABLES_EXCLUIDAS.contains(name)) {
            SpELTrace.log("Variable usada: #" + name, value);
        }
        return value;
    }

    @Override
    public void setVariable(String name, Object value) {
        super.setVariable(name, value);
        if (SpELTrace.isEnabled()) {

            // No loguear si la variable está en la lista de exclusión
            if (VARIABLES_EXCLUIDAS.contains(name)) {
                return;
            }
            boolean loggable = true;

            if (value instanceof Number num) {
                // Convertir a BigDecimal para comparación precisa
                loggable = (new BigDecimal(num.toString())).compareTo(BigDecimal.ZERO) != 0;
            }
            
            if (loggable) {
                SpELTrace.logVariable("Variable seteada: #" + name, value);
            }
            
        }
    }
}