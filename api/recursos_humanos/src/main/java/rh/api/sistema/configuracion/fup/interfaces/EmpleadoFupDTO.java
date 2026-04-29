package rh.api.sistema.configuracion.fup.interfaces;

import java.util.Date;

import lombok.Data;

import java.util.Date;

@Data
public class EmpleadoFupDTO {

    private String nombre;
    private String PrimerApellido;
    private String SegundoApellido;
    private Long numeroEmpleado;
    private String region;
    private String tipoNomina;
    private String numeroSeguroSocial;
    private String centroDeTrabajo;
    private String curp;
    private String sexo;
    private Date antiguedad;
    private String nivelMaximoPreparacion;
    private String primerApellido;
    private String segundoApellido;
}
