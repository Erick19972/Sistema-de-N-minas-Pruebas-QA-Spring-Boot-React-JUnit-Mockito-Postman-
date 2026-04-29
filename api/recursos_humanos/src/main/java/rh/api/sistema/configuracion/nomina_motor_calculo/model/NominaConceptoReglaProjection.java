package rh.api.sistema.configuracion.nomina_motor_calculo.model;

import java.math.BigDecimal;

public interface NominaConceptoReglaProjection {

    Long getId();

    String getCodigoEstatal();

    String getCodigoFederal();

    String getDescripcion();

    Integer getOrdenEjecucion();

    String getTipo();

    String getTipoRegla();

    String getContenidoRegla();

    Boolean getIsrExento();

    Boolean getPiramidal();

    Boolean getIsstezac();


    String getTipoConcepto();

    String getTipoReferenciaEconomicaExenta();

    BigDecimal getValorReferenciaEconomicaExenta();
    
    Boolean getIsrParcialmenteExento();

    Boolean getVisibleRecibo();

    Boolean getIsrPersonalizado();

    String getTipoReglaIsrPersonalizado();

    String getContenidoReglaIsrPersonalizado();
}
