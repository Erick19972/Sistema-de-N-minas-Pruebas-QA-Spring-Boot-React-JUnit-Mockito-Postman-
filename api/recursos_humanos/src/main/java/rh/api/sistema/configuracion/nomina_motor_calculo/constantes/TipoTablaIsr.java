package rh.api.sistema.configuracion.nomina_motor_calculo.constantes;


import java.util.Arrays;

public enum TipoTablaIsr {
    
    DESCONOCIDO(0),

    QUINCENAL(1),

    MENSUAL(2),

    ANUAL(3)
    ;

    private final Integer codigo;

    TipoTablaIsr(Integer codigo) {
        this.codigo = codigo;
    }

    public Integer getCodigo() {
        return codigo;
    }

    public static TipoTablaIsr fromCodigo(Integer codigo) {
        return Arrays.stream(values())
                     .filter(t -> t.codigo.equals(codigo))
                     .findFirst()
                     .orElse(DESCONOCIDO);
    }
}
