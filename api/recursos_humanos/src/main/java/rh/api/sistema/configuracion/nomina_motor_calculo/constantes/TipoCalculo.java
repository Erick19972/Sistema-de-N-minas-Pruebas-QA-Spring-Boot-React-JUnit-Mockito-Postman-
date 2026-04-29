package rh.api.sistema.configuracion.nomina_motor_calculo.constantes;
import java.util.Arrays;

public enum TipoCalculo {


    DESCONOCIDO(0),

    MONTO(1),


    FORMULA_CONCEPTO(2)
    
    ;


    private final Integer codigo;

    TipoCalculo(Integer codigo) {
        this.codigo = codigo;
    }

    public Integer getCodigo() {
        return codigo;
    }

    public static TipoCalculo fromCodigo(Integer codigo) {
        return Arrays.stream(values())
                     .filter(t -> t.codigo.equals(codigo))
                     .findFirst()
                     .orElse(DESCONOCIDO);
    }
}
