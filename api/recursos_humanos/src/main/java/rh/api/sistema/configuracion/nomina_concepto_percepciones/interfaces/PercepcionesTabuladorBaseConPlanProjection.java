package rh.api.sistema.configuracion.nomina_concepto_percepciones.interfaces;

import java.math.BigDecimal;

public interface PercepcionesTabuladorBaseConPlanProjection {

    String getPuesto() ;
    String getClaveFederal() ;
    String getCategoria();
    BigDecimal getMonto();
    String getDescripcion();
    String getPeriodicidad();
    String getTipo();
    String getFormulaDescripcion() ;
    String getGravaISR() ;
    String getCodigoEstatal();
    String getCodigoFederal() ;

}