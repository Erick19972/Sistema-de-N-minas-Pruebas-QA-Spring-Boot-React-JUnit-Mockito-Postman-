package rh.api.sistema.configuracion.nomina_motor_calculo.validadores;

import org.kie.api.builder.Message;
import org.kie.api.builder.Results;
import org.kie.api.io.ResourceType;
import org.kie.internal.utils.KieHelper;
import org.springframework.stereotype.Component;
/**
 * Componente que valida la sintaxis de una regla Drools proporcionada en formato DRL.
 * <p>
 * Utiliza {@link KieHelper} para analizar el contenido de la regla y reportar cualquier
 * error de compilación o sintaxis. Si se detecta algún mensaje de nivel {@link Message.Level#ERROR},
 * se lanza una excepción {@link IllegalArgumentException} detallando los errores encontrados.
 * </p>
 */
@Component
public class DroolsValidator {

    /**
     * Valida la regla Drools en texto plano (DRL).
     * <p>
     * Recibe el contenido completo de la regla en formato DRL, lo agrega a un {@link KieHelper},
     * y verifica si existen errores de compilación o sintaxis. En caso de encontrar
     * mensajes de nivel {@link Message.Level#ERROR}, se lanza una excepción
     * {@link IllegalArgumentException} indicando que la regla es inválida, junto con
     * los mensajes de error.
     * </p>
     *
     * @param reglaDrl cadena de texto que contiene la regla Drools en formato DRL; no debe ser {@code null} ni vacía.
     * @throws IllegalArgumentException si la regla Drools contiene errores de compilación o sintaxis.
     */
    public void validar(String reglaDrl) {
        KieHelper helper = new KieHelper();
        helper.addContent(reglaDrl, ResourceType.DRL);
        Results results = helper.verify();
        if (results.hasMessages(Message.Level.ERROR)) {
            throw new IllegalArgumentException("Regla Drools inválida: " + results.getMessages());
        }
    }
}