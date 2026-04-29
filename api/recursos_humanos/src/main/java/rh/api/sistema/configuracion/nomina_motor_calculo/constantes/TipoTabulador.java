package rh.api.sistema.configuracion.nomina_motor_calculo.constantes;


import java.util.Arrays;

public enum TipoTabulador {
    DESCONOCIDO(0),

    CON_PLAN(1),


    SIN_PLAN(2),

    INTERINO(3)

    ;


    private final Integer codigo;

    TipoTabulador(Integer codigo) {
        this.codigo = codigo;
    }

    public Integer getCodigo() {
        return codigo;
    }

    public static TipoTabulador fromCodigo(Integer codigo) {
        return Arrays.stream(values())
                     .filter(t -> t.codigo.equals(codigo))
                     .findFirst()
                     .orElse(DESCONOCIDO);
    }
}
