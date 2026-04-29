package rh.api.sistema.configuracion.reportes_pagos.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DatosRequestNoAdeudo {

    private String fecha;
    private String nombre;
    private String filiacion;
    private String cct;
    private String region;
    private String motivo;
    private String integro;

    // NUEVO
    private Boolean convenio;

}
