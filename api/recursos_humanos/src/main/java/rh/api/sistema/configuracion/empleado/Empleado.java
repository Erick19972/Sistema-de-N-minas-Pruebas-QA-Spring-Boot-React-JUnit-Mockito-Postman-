package rh.api.sistema.configuracion.empleado;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class Empleado {

    private Integer idNumeroEmpleado;

    private Integer idPersona;

    private String cedula;

    private Integer anioEgreso;

    private String nivelMaximoDeEstudiosId;

    private String escuelaEgreso;

    private Integer area;

    private String actInact;

    private Integer folioCredencial;

    private String email;

    private String telefono;

    private String NSS;

    private String CURP;

    private Integer generoId;

    private String estadoCivilId;

    private Integer filiacionId;
}
