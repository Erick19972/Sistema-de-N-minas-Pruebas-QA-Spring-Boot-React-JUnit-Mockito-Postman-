package rh.api.sistema.configuracion.empleado.dto;

import lombok.*;

@Data
public class EmpleadoPlazaDTO{

    private Integer idNumeroEmpleado;
    private String cedula;
    private Integer anioEgreso;
    private String nivelMaximoDeEstudiosId;
    private String escuelaEgreso;
    private Integer area;
    private String actInact;
    private String email;
    private String telefono;
    private String NSS;
    private String CURP;
    private String genero; // id
    private String estadoCivil; // id

    private Integer filiacionId;

    private String rfc;
    private String nombre;
    private String primerApellido;
    private String segundoApellido;

    private String folioCredencial;

    private String desde;
    private String hasta;
     
    

}
