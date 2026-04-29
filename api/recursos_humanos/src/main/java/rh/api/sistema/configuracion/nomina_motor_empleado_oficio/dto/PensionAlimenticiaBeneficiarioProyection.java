package rh.api.sistema.configuracion.nomina_motor_empleado_oficio.dto;

public interface PensionAlimenticiaBeneficiarioProyection {

    public Integer getId();
    public String getRfc_beneficiario();
    public String getBanco();
    public String getNumeroCuenta();
    public Double getImporte();
    public Integer getNum_quincena_inicio();
    public Integer getNum_quincena_fin();
    public Boolean getAplicar_aguinaldo();
    public Boolean getAplicar_vacaciones();
    public Boolean getAplicar_bonos();
    public Boolean getAplicar_incapacidades();
    public Boolean getAplicar_pagos_extras();
    public Integer getTipo_calculo();
    public String getFormula();

}
