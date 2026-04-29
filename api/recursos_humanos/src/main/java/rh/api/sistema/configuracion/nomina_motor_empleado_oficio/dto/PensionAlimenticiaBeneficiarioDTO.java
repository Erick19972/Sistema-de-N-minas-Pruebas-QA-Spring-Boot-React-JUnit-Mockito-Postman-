package rh.api.sistema.configuracion.nomina_motor_empleado_oficio.dto;

import lombok.Data;

@Data
public class PensionAlimenticiaBeneficiarioDTO {

    private Integer id;
    private Boolean esNuevo;
    private String rfc_beneficiario;
    private String banco;
    private String numeroCuenta;
    private Long idRegla;
    private Double importe;
    // private Integer num_quincena_inicio;
    // private Integer num_quincena_fin;
    // private Integer tipo_calculo;
    // private Double monto;
    // private String formula;
    // private CalculosDTO calculos_extras;
    //private Boolean aplicar_aguinaldo;
    //private Boolean aplicar_vacaciones;
    //private Boolean aplicar_bonos;
    //private Boolean aplicar_incapacidades;
    //private Boolean aplicar_pagos_extras;
    
    

}
