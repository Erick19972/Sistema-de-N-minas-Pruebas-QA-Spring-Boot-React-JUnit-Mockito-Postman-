package rh.api.sistema.configuracion.nomina_motor_calculo.constantes;

import java.util.Arrays;

public enum TipoEmpleadoPlaza {
    DESCONOCIDO("0"),
    BASE("E"),
    INTERINO("I")
    ;

    private final String codigo;

    TipoEmpleadoPlaza(String codigo) {
        this.codigo = codigo;
    }

    public String getCodigo() {
        return codigo;
    }

    public static TipoEmpleadoPlaza fromCodigo(String codigo) {
        return Arrays.stream(values())
                     .filter(t -> t.codigo.equals(codigo))
                     .findFirst()
                     .orElse(DESCONOCIDO);
    }
}
