package rh.api.sistema.configuracion.nomina_motor_calculo.model;

import java.math.BigDecimal;

public interface NominaEmpleadoInfoProjection {


    Long getId();

    Long getIdMovimiento();

    Long getIdConcepto();

    Long getIdEmpleado();

    Integer getTipoCalculo();

    String getCodigoEstatal();

    String getCodigoFederal();

    String getDescripcion();

    String getTipoRegla();

    String getContenidoRegla();

    BigDecimal getMonto();
    
    Integer getOrdenEjecucion();

    String getTipoConcepto();

    Boolean getIsrExento();

    Boolean getPiramidal();
    
    Boolean getIsstezac();

    String getTipo();

    Integer getDesde();

    Integer getHasta();

    String getTipoReferenciaEconomicaExenta();

    BigDecimal getValorReferenciaEconomicaExenta();

    Boolean getIsrParcialmenteExento();

    Boolean getVisibleRecibo();

    Boolean getIsrPersonalizado();

    String getTipoReglaIsrPersonalizado();

    String getContenidoReglaIsrPersonalizado();
}
