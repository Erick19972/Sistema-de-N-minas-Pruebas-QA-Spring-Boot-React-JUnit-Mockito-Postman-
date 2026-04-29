package rh.api.sistema.configuracion.nomina_motor_calculo.constantes;


import java.util.Arrays;

public enum TipoReferenciaEconomica {
       
    DESCONOCIDO("DESCONOCIDA"),

    UMA("UMA"),

    SALARIO_MINIMO("SALARIO MINIMO")

    ;

    private final String codigo;

    TipoReferenciaEconomica(String codigo) {
        this.codigo = codigo;
    }

    public String getCodigo() {
        return codigo;
    }

    public static TipoReferenciaEconomica fromCodigo(String codigo) {
        return Arrays.stream(values())
                     .filter(t -> t.codigo.equals(codigo))
                     .findFirst()
                     .orElse(DESCONOCIDO);
    }
}
