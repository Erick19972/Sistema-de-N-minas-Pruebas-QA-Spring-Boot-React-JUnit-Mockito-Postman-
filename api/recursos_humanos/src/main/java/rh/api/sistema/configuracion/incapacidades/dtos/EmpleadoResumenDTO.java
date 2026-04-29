package rh.api.sistema.configuracion.incapacidades.dtos;

import lombok.Data;

@Data
public class EmpleadoResumenDTO {
    private Integer id;
    private String numeroEmpleado;
    private String tipoEmpleado;
    private String curp;
    private String nss;
    private String email;
    private String telefono;
    private PersonaResumenDTO persona;
    private String estudios;
}