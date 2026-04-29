package rh.api.sistema.configuracion.nomina_motor_calculo.constantes;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

public enum NominaStatus {
    CHEQUE_PAGADO,
    DEPOSITO_PAGADO,
    CHEQUE_CANCELADO,
    CHEQUE_REINTEGRADO,
    CHEQUE_REINTEGRADO_PARCIAL,
    DEPOSITO_REINTEGREGADO,
    DEPOSITO_REINTEGREGADO_PARCIAL,
    CHEQUE_IMPRESO,
    PRE_NOMINA,
    PAGO_DEMASIA,
    TMP1_JM,
    TMP2_JM,
    BLOQUEADO;


    private static final Set<String> ALLOWED =
            Arrays.stream(values()).map(Enum::name).collect(Collectors.toUnmodifiableSet());

    public static NominaStatus from(String name) {
        if (name == null) {
            throw new IllegalArgumentException("Valor nulo. Permitidos: " + String.join(", ", ALLOWED));
        }

        return Arrays.stream(values())
                .filter(t -> t.name().toUpperCase().equals(name.toUpperCase()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Valor invalido: " + name + ". Permitidos: " + String.join(", ", ALLOWED)));
    }
}
