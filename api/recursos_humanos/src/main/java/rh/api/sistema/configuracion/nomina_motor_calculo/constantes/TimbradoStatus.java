package rh.api.sistema.configuracion.nomina_motor_calculo.constantes;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

//Maximo 20 Caracteres
public enum TimbradoStatus {
    TIMBRADO,
    NO_TIMBRADO,
    CANCELADO;

    private static final Set<String> ALLOWED =
            Arrays.stream(values()).map(Enum::name).collect(Collectors.toUnmodifiableSet());

    public static TimbradoStatus from(String name) {
        
        if (name == null) {
            throw new IllegalArgumentException("Valor nulo. Permitidos: " + String.join(", ", ALLOWED));
        }

        return Arrays.stream(values())
                .filter(t -> t.name().equals(name))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Valor invalido: " + name + ". Permitidos: " + String.join(", ", ALLOWED)));
    }
}
