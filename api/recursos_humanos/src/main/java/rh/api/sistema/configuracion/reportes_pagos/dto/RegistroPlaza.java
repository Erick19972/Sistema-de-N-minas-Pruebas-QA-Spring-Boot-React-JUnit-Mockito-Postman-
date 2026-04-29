package rh.api.sistema.configuracion.reportes_pagos.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegistroPlaza {
 
    private String plaza;
    private String cct;
    private String ns;
    private String cheque;
    
    private String qnaInicio;   
    private String qnaFin;
    private String qnaProc;

    private String estadoPago;

    private String percepcion;
    private String deduccion;
    private String liquido;

}
