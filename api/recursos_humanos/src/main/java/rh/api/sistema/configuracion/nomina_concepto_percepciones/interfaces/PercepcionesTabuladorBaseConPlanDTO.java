package rh.api.sistema.configuracion.nomina_concepto_percepciones.interfaces;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class PercepcionesTabuladorBaseConPlanDTO {

    private String puesto;
    private String claveFederal;
    private String categoria;
    private BigDecimal monto;
    private String descripcion;
    private String periodicidad;
    private String tipo;
    private String formulaDescripcion;
    private String gravaISR;
    private String codigoEstatal;
    private String codigoFederal;
    private Long plazaId;

    
}
