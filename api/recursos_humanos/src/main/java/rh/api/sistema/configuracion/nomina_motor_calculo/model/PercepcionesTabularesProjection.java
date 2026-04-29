package rh.api.sistema.configuracion.nomina_motor_calculo.model;

import java.math.BigDecimal;

public interface PercepcionesTabularesProjection {
    
    Long getId();
    String getPuesto() ;
    String getClaveFederal() ;
    String getCategoria();
    BigDecimal getMonto();
    String getDescripcion();
    String getTipo();
    String getFormulaDescripcion() ;
    String getCodigoEstatal();
    String getCodigoFederal() ;
    Integer getOrdenEjecucion();
    Boolean getIsrExento();
    Boolean getPiramidal();
    Boolean getIsstezac();
    String getTipoConcepto();
    Boolean getIsrParcialmenteExento();
    String getTipoReferenciaEconomicaExenta();
    BigDecimal getValorReferenciaEconomicaExenta();
    Boolean getVisibleRecibo();
    Boolean getIsrPersonalizado();
}
