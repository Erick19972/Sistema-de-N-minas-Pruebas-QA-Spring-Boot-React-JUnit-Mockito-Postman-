package rh.api.sistema.configuracion.nomina_motor_calculo.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.Data;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.NominaStatus;
@Data
public class NominaMotorTotalesDTO {

    private Long empleadoId;
    
    private Long plazaId;

    private Long id;
    @JsonIgnore
    private String jobId;
    @JsonIgnore
    private String subjobid;

    private Integer numeroEmpleado;

    private String claveCct;

    private String rfc;

    private String nombre;

    private String primerApellido;

    private String segundoApellido;


    private String email;

    private String telefono;

    private String nss;

    private String curp;

    private String descPuesto;

    private String descClaveFederal;

    private String descCategoria;


    private BigDecimal totalPercepciones;
    private BigDecimal totalDeducciones;
    private BigDecimal totalNeto;
    private LocalDateTime fechaHoraRegistro;


    private Integer desde;

    private Integer hasta;

    private NominaStatus status;
    
    private List<NominaMotorTotalesConceptosDTO> conceptos;

    private String cuentaClabe;
    private String banco;
    private String codigoPostal;
    private String tipoEmpleado;
    private String region;
    private String habilitado;
    private String zonaEscolar;
    private String cctZona;
    private String cctRegion;
    private String nombreModelo;
    private String subNombreModelo;
}
