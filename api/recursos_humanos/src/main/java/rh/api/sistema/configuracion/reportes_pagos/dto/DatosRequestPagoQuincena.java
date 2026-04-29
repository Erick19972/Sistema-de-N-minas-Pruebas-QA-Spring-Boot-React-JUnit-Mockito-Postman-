package rh.api.sistema.configuracion.reportes_pagos.dto;


import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DatosRequestPagoQuincena {

    private String fecha;
    private String rfc;
    private String nombre;
    private String cheque;
    private String plaza;
    private String nivel;
    private String cct;
    private String ud;
    private String estatus;

    private String qnaPago;
    private String qnaInicio;
    private String qnaFin;
    private String qnaProc;
    private String cuenta;
    
    private String percepciones;
    private String deducciones;
    private String liquido;

    private List<ConceptoPagoQuincena> listPercepciones;
    private List<ConceptoPagoQuincena> listDeducciones;

    
}
