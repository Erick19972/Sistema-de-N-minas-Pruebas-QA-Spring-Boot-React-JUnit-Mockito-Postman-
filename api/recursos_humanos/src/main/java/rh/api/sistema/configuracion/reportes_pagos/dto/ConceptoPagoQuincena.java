package rh.api.sistema.configuracion.reportes_pagos.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ConceptoPagoQuincena {
    
    private String cpto;
    private String denominacion;
    private String desde;
    private String hasta;
    private String importe;
}
