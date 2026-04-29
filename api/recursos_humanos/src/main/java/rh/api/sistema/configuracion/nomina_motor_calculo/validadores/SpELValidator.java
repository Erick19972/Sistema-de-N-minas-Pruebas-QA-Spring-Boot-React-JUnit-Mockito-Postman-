package rh.api.sistema.configuracion.nomina_motor_calculo.validadores;

import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.stereotype.Component;
/**
 * Componente que valida la sintaxis de expresiones SpEL.
 * <p>
 * Utiliza un {@link SpelExpressionParser} para intentar compilar la fórmula proporcionada.
 * Si la expresión no es válida, el parser lanzará una excepción en tiempo de ejecución.
 * </p>
 */
@Component
public class SpELValidator {
     /**
     * Parser utilizado para compilar y validar expresiones SpEL.
     */
    private final ExpressionParser parser = new SpelExpressionParser();

    /**
     * Valida que la fórmula dada sea una expresión SpEL válida.
     * <p>
     * Intentará compilar la expresión mediante el {@link SpelExpressionParser}. 
     * Si la sintaxis es incorrecta, se propagará la excepción correspondiente
     * (por ejemplo, {@code ParseException} o {@code SpelParseException}).
     * </p>
     *
     * @param formula cadena de texto que contiene la expresión SpEL a validar; no debe ser {@code null} ni vacía.
     * @throws org.springframework.expression.ParseException
     *         si la expresión SpEL no se puede parsear correctamente.
     * @throws IllegalArgumentException
     *         si la fórmula es {@code null} o vacía, ya que el parser podría no manejar estos casos explícitamente.
     */
    public void validar(String formula) {
        if (formula == null || formula.trim().isEmpty()) {
            throw new IllegalArgumentException("La fórmula SpEL no puede ser nula ni vacía.");
        }
        parser.parseExpression(formula);
    }
}