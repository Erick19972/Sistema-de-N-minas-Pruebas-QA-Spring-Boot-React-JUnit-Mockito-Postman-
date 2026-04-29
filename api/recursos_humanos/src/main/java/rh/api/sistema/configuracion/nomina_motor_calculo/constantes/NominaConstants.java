package rh.api.sistema.configuracion.nomina_motor_calculo.constantes;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.List;

public final class NominaConstants {
    
    private NominaConstants(){

    }
    public static final Integer ZERO = 0;

    public static final String VACIO = "";

    public static final String PENDIENTE = "Pendiente";

    public static final BigDecimal DOS = BigDecimal.valueOf(2);


    public static final BigDecimal TOLERANCIA_PIRAMIDACION_ISR = new BigDecimal("0.01");

    /**
     * Número de decimales a utilizar en los cálculos de ISR.
     */
    public static final int DECIMALES_CALCULO_ISR = 2;


    public static final RoundingMode REDONDEO_CALCULO_ISR = RoundingMode.HALF_UP;

    public static final int DECIMALES_CALCULO_CONCEPTOS = 2;


    public static final RoundingMode REDONDEO_CALCULO_CONCEPTOS = RoundingMode.HALF_UP;

    public static final int MAXIMO_REGISTROS_PERMITIDOS = 10000;

    public static final int MAXIMO_REGISTROS_PERMITIDOS_REPROCESO = 10000;

    public static final int TAMANIO_SUBLOTE = 1000;



    public static final String CONCEPTO_ESTATAL_PERCEPCION_SUELDO = "CONCEPTO_ESTATAL_PERCEPCION_SUELDO";


    public static final String CONCEPTO_ESTATAL_DEDUCCION_ISR = "CONCEPTO_ESTATAL_DEDUCCION_ISR";


    public static final String LIMITE_PERCEPCEPCIONES_GRAVABLES_MENSUAL_SUBSIDIO_EMPLEO = "LIMITE_PERCEPCEPCIONES_GRAVABLES_MENSUAL_SUBSIDIO_EMPLEO";

    public static final String MONTO_SUBSIDIO_EMPLEO = "MONTO_SUBSIDIO_EMPLEO";

    public static final String MONTO_UMA_DIARIA = "MONTO_UMA_DIARIA";

    public static final String MONTO_SALARIO_MINIMO_DIARIO = "MONTO_SALARIO_MINIMO_DIARIO";

    public static final String NOMINA_ORDINARIA_BASE_P_CONCEPTOS_NO_VISIBLE = "NOMINA_ORDINARIA_BASE_P_CONCEPTOS_NO_VISIBLE";

    public static final String INSERT_NOMINA_MOTOR_TOTALES_CONCEPTOS ="INSERT INTO nomina_motor_totales_conceptos (totales_nomina_id, tipo_concepto, clave_estatal, clave_federal, descripcion, monto, desde, hasta, visible_recibo, status, job_id, periodo_aplicacion) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    public static final String INSERT_NOMINA_MOTOR_TOTALES_CONCEPTOS_TRAZA ="INSERT INTO nomina_motor_totales_conceptos_traza (totales_concepto_id, trace_log, fecha_creacion) VALUES (?, ?, ?)";
    public static final String INSERT_NOMINA_MOTOR_TOTALES_CONCEPTOS_Y_TRAZA = "SELECT insertar_concepto_y_trazas_lista(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?::text[])";
    public static final String DEFAULT_PORCENTAJE_CONCEPTO_ESTATAL_DEDUCCION_ISSSTEZAC = "DEFAULT_PORCENTAJE_CONCEPTO_ESTATAL_DEDUCCION_ISSSTEZAC";

    public static final String NOMINA_ORDINARIA_BASE_CONCEPTOS_POST_ISR = "NOMINA_ORDINARIA_BASE_CONCEPTOS_POST_ISR";

    public static final List<String> PARAMETROS_OBLIGATORIOS = List.of(
        CONCEPTO_ESTATAL_PERCEPCION_SUELDO,
        CONCEPTO_ESTATAL_DEDUCCION_ISR,
        LIMITE_PERCEPCEPCIONES_GRAVABLES_MENSUAL_SUBSIDIO_EMPLEO,
        MONTO_SUBSIDIO_EMPLEO,
        MONTO_UMA_DIARIA,
        MONTO_SALARIO_MINIMO_DIARIO,
        NOMINA_ORDINARIA_BASE_P_CONCEPTOS_NO_VISIBLE,
        DEFAULT_PORCENTAJE_CONCEPTO_ESTATAL_DEDUCCION_ISSSTEZAC,
        NOMINA_ORDINARIA_BASE_CONCEPTOS_POST_ISR
    );
    public static final int DECIMALES_MAXIMO_DIVISION_SIN_REDONDEAR = 12;
    public static final DecimalFormat FORMATO_MILES = new DecimalFormat("#,###.##########");

}
