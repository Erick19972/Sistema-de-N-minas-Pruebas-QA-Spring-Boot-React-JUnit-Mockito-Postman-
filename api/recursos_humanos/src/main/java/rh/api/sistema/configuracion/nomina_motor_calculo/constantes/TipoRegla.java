package rh.api.sistema.configuracion.nomina_motor_calculo.constantes;

/**
 * Enumeración que define los tipos de reglas disponibles para evaluación.
 * <p>
 * Se utilizan principalmente para indicar si una regla debe procesarse
 * mediante SpEL (Spring Expression Language) o mediante Drools.
 * </p>
 */
public enum TipoRegla {
    /**
     * Regla definida en formato SpEL (Spring Expression Language).
     * <p>
     * Se utiliza cuando la expresión está escrita conforme a la sintaxis de
     * Spring Expression Language y debe evaluarse mediante un {@code ExpressionParser}.
     * </p>
     */
    SPEL,
    /**
     * Regla definida para evaluarse mediante Drools.
     * <p>
     * Indica que la lógica de la regla está escrita en el lenguaje de
     * reglas de Drools y debe procesarse usando un motor de reglas Drools.
     * </p>
     */
    DROOLS,


    DESCONOCIDO
}
