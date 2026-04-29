package rh.api.sistema.configuracion.nomina_motor_calculo.dto;

import java.math.BigDecimal;

import lombok.Data;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoEmpleadoPlaza;

@Data
public class PlazaEmpleadoPuestoDTO {
    private String numeroEmpleado;
    private Long plazaId;
    private Long empleadoId;
    private Long id;
    private Long puestoId;
    private String plazaConcat;
    private String claveCct;
    private String clavePresupuestal;
    private String conPlaza;
    private int horas;
    private String categoriaPuesto;
    private String subUnidad;
    private String codigoPago;
    private String unidad;
    private String desde;
    private String hasta;
    private Long claveFederalId;
    private Long categoriaId;
    private Long catPuestoId;
    private Long modeloId;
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
    private String tipoModelo;
    private TipoEmpleadoPlaza tipoEmpleadoPlaza;
    private Integer anioServicio;
    private BigDecimal porcentajeEmpleadoIssstezac;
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
