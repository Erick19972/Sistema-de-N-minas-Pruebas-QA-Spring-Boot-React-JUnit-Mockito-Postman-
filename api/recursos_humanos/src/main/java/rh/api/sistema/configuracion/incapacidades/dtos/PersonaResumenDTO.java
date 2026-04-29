package rh.api.sistema.configuracion.incapacidades.dtos;

import lombok.Data;

@Data
public class PersonaResumenDTO {
    private Integer idPersona;
    private String rfc;
    private String nombre;
    private String primerApellido;
    private String segundoApellido;
}