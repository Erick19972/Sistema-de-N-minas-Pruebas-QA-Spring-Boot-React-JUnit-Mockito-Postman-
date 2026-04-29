package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Data;


@Data
@Entity
@Table(name="nomina_motor_beneficiario_pension_alimenticia")
public class NominaMotorBeneficiarioPensionAlimenticiaEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id; 

    @Column(name = "es_nuevo")
    private Boolean esNuevo;

    @Column(name = "rfc_beneficiario")
    private String rfcBeneficiario;

    @Column(name = "banco")
    private String banco;

    @Column(name = "numero_cuenta")
    private String numeroCuenta;

    @Column(name = "importe")
    private Double importe;

    @Column(name = "numero_quincena_inicio")
    private Integer numeroQuincenaInicio;

    @Column(name = "numero_quincena_fin")
    private Integer numeroQuincenaFin;

    @Column(name = "tipo_calculo")
    private Integer tipoCalculo;

    @Column(name = "formula")
    private String formula;

    @Column(name = "monto")
    private Double monto;

    @Column(name = "id_regla") 
    private Long idRegla;

    @Column(name = "empleado_por_oficio_id") 
    private Long empleadoPorOficioId;
    

    public Long getIdRegla() {
        return idRegla;
    }

    public void setIdRegla(Long idRegla) {
        this.idRegla = idRegla;
    }

    public Long getEmpleadoPorOficioId() {
        return empleadoPorOficioId;
    }

    public void setEmpleadoPorOficioId(Long empleadoPorOficioId) {
        this.empleadoPorOficioId = empleadoPorOficioId;
    }
    
    /*@Column(name = "aplicar_bonos")
        private Boolean aplicarBonos;

        @Column(name = "aplicar_vacaciones")
        private Boolean aplicarVacaciones;

        @Column(name = "aplicar_incapacidades")
        private Boolean aplicarIncapacidades;

        @Column(name = "aplicar_pagos_extras")
        private Boolean aplicarPagosExtras;

        @Column(name = "aplicar_aguinaldo")
        private Boolean aplicarAguinaldo;
    */

    

}
