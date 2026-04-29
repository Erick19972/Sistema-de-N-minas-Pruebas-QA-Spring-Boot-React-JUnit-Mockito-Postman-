package rh.api.sistema.configuracion.nomina_motor_calculo.constantes;

public enum TipoNomina {
    ORDINARIA;

    public static TipoNomina fromString(String value) {
        if (value == null) return null;
        try {
            return TipoNomina.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
