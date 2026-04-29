package rh.api.sistema.configuracion.empleado.dto;

import jakarta.persistence.Column;
import lombok.Data;

@Data
public class CrearEmpleadoInterinoRequest {
    // persona
    private String nombre;
    private String primerApellido;
    private String segundoApellido;
    private String rfc;

    // empleado
    private String numeroEmpleado;
    private String nss;
    private String estudios;
    private String CuentaClabe;
    private String metodoPago;
    private String banco;

}
