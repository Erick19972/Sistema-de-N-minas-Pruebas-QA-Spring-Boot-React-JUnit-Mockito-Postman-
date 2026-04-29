package rh.api.sistema.configuracion.reportes_pagos.dto;

import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class IngresoPorConcepto {
    
    private String fecha;
    private String nombre;
    private String rfc;

    private String tipoConcepto;
     private String qnaInicio;   
    private String qnaFin;
    private String total;

    private List<RegistroPlaza> registros;

}
