package rh.api.sistema.configuracion.nomina_motor_calculo.constantes;

import java.util.Arrays;

public enum TipoConcepto {


    PERCEPCION("P"),


    DEDUCCION("D")

    ;


    private final String codigo;

    TipoConcepto(String codigo) {
        this.codigo = codigo;
    }

    public String getCodigo() {
        return codigo;
    }

    public static TipoConcepto fromCodigo(String codigo) {
        return Arrays.stream(values())
                     .filter(t -> t.codigo.equals(codigo))
                     .findFirst()
                     .orElse(PERCEPCION);
    }
}
