package rh.api.sistema.configuracion.nomina_motor_calculo.domain.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.NominaStatus;
@Entity
@Table(name = "nomina_motor_totales")
@Data
public class NominaMotorTotalesEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "job_id", nullable = false)
    private String jobId; // relación al Job

    @Column(name = "subjobid", nullable = false)
    private String subjobid; // relación al SubJob

    @Column(name = "empleado_id")
    private Long empleadoId; // ID del empleado

    @Column(name = "plaza_id")
    private Long plazaId; // ID de la plaza

    @Column(name = "total_percepciones")
    private BigDecimal totalPercepciones;

    @Column(name = "total_deducciones")
    private BigDecimal totalDeducciones;

    @Column(name = "total_neto")
    private BigDecimal totalNeto;

    @Column(name = "fecha_hora_registro", nullable = false)
    private LocalDateTime fechaHoraRegistro;


    @Column(name = "numero_empleado")
    private String numeroEmpleado;

    @Column(name = "clave_cct")
    private String claveCct;

    private String rfc;

    private String nombre;

    @Column(name = "primer_apellido")
    private String primerApellido;

    @Column(name = "segundo_apellido")
    private String segundoApellido;


    private String email;

    private String telefono;

    private String nss;

    private String curp;

    @Column(name = "puesto_name")
    private String descPuesto;

    @Column(name = "cvefed")
    private String descClaveFederal;

    @Column(name = "categoria_name")
    private String descCategoria;

    private Integer desde;

    private Integer hasta;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private NominaStatus status;

    @OneToMany(mappedBy = "totalesNomina", fetch = FetchType.LAZY,cascade = CascadeType.ALL, orphanRemoval = true)
    private List<NominaMotorTotalesConceptosEntity> conceptos= new ArrayList<>();

    @Column(name = "cuenta_clabe", length = 255)
    private String cuentaClabe;

    @Column(name = "banco",length = 255)
    private String banco;
    
    @Column(name = "codigo_postal")
    private String codigoPostal;
    
    @Column(name = "tipo_empleado", length = 255)
    private String tipoEmpleado;
    
    private String region;
    
    private String habilitado;
    
    @Column(name = "zona_escolar")
    private String zonaEscolar;
    
    @Column(name = "cct_zona")
    private String cctZona;
    
    @Column(name = "cct_region")
    private String cctRegion;
    
    @Column(name = "nombre_modelo",length = 255)
    private String nombreModelo;
    
    @Column(name = "sub_nombre_modelo",length = 255)
    private String subNombreModelo;

    @Column(name = "trace_log", columnDefinition = "TEXT")
    private String traceLog;
}
