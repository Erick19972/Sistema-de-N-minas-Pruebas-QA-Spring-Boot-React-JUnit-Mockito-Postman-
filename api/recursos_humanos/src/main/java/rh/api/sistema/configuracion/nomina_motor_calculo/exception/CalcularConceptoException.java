package rh.api.sistema.configuracion.nomina_motor_calculo.exception;

/**
 * Excepción dedicada para errores ocurridos durante la ejecución de reglas Drools/Spel.
 */
public class CalcularConceptoException extends RuntimeException{
    public CalcularConceptoException(String message) {
        super(message);
    }

    public CalcularConceptoException(String message, Throwable cause) {
        super(message, cause);
    }
}
