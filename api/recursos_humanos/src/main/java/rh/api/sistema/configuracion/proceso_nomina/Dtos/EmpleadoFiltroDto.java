package rh.api.sistema.configuracion.proceso_nomina.Dtos;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class EmpleadoFiltroDto {
    private Integer idRegistroEmpleado;
    private String numeroEmpleado;
    private String rfc;
    private String nombre;
    private String primerApellido;
    private String segundoApellido;
    private String curp;
    private String centroTrabajo;
    private String plazaPresupuestal;
    private String claveFederal;
    private String puesto;
    private String categoria;
    private String codigoPago;
    private String unidad;
    private String subUnidad;
    private Integer horas;
    private String claveCct;
    private String region;
    private String centroTrabajoRegion;
    private String claveZona;
    private String zonaEscolar;
    private Integer modeloId;
    private String modeloNombre;
    private String tipoNomina;
    private String tipoModelo;
    private String modeloSubNombre;
    private Long plazaId;
    private String actividad;
    private String componente;
    private String objetivo;
    private String programa;
    private String proyecto;
    private String subPrograma;
    private String unid;
}
