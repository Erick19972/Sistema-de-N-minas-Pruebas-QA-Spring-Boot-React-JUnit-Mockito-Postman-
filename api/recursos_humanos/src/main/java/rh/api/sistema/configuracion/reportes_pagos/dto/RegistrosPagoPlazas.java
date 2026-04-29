package rh.api.sistema.configuracion.reportes_pagos.dto;

import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegistrosPagoPlazas {
    
    private String fecha;
    private String nombre;
    private String rfc;

    private String percepciones;
    private String deducciones;
    private String liquido;

    private List<RegistroPlaza> registros;

}
