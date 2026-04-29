package rh.api.sistema.configuracion.nomina_motor_calculo.mapper;

import org.mapstruct.Mapper;

import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoCalculo;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoConcepto;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoConceptoPercepcion;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoEmpleadoPlaza;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoReferenciaEconomica;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoRegla;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoTablaIsr;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoTabulador;

@Mapper(componentModel = "spring")
public class TipoMapperHelper {

    public static TipoCalculo mapTipoCalculo(Integer tipoCalculo) {
        if (tipoCalculo == null) return TipoCalculo.DESCONOCIDO;
        return switch (tipoCalculo) {
            case 1 -> TipoCalculo.MONTO;
            case 2 -> TipoCalculo.FORMULA_CONCEPTO;
            default -> TipoCalculo.DESCONOCIDO;
        };
    }

    public static TipoRegla mapTipoFormula(String tipoRegla) {
        if (tipoRegla == null || tipoRegla.trim().isEmpty() ) return TipoRegla.DESCONOCIDO;
        return switch (tipoRegla) {
            case "SPEL" -> TipoRegla.SPEL;
            case "DROOLS" -> TipoRegla.DROOLS;
            default ->  TipoRegla.DESCONOCIDO;
        };
    }

    public static TipoConceptoPercepcion mapTipoConceptoPercepcion(String tipoConcepto) {
        if (tipoConcepto == null || tipoConcepto.trim().isEmpty() ) return TipoConceptoPercepcion.DESCONOCIDO;
        return switch (tipoConcepto) {
            case "TABULAR" -> TipoConceptoPercepcion.TABULAR;
            case "CRITERIO" -> TipoConceptoPercepcion.CRITERIO;
            case "CASOS" -> TipoConceptoPercepcion.CASOS;
            default ->  TipoConceptoPercepcion.DESCONOCIDO;
        };
    }

    public static TipoTablaIsr mapTipoTablaIsr(Integer codigo) {
        if (codigo == null) return TipoTablaIsr.DESCONOCIDO;
        return TipoTablaIsr.fromCodigo(codigo);
        
    }

    public static TipoTabulador mapTipoTabulador(Integer codigo) {
        if (codigo == null) return TipoTabulador.DESCONOCIDO;
        return TipoTabulador.fromCodigo(codigo);
    }

    public static TipoConcepto mapTipoConcepto(String codigo) {
        if (codigo == null) return TipoConcepto.PERCEPCION;
        return TipoConcepto.fromCodigo(codigo);
    }

    public static TipoReferenciaEconomica mapTipoReferenciaEconomica(String codigo) {
        if (codigo == null) return TipoReferenciaEconomica.DESCONOCIDO;
        return TipoReferenciaEconomica.fromCodigo(codigo);
    }

    public static TipoEmpleadoPlaza mapTipoEmpleadoPlaza(String codigo) {
        if (codigo == null) return TipoEmpleadoPlaza.DESCONOCIDO;
        return TipoEmpleadoPlaza.fromCodigo(codigo);
    }
}
