package rh.api.sistema.configuracion.personas;

import java.io.Serializable;


import lombok.Data;
/**
 * Objeto de transferencia de datos (DTO) que representa la información básica de una persona.
 * Implementa {@link Serializable} para permitir su uso en operaciones de IO y transporte de datos.
 */
@Data
public class PersonaDTO  implements Serializable{

/**
     * Identificador único de la persona.
     */
    private Integer idPersona;

    /**
     * Registro Federal de Contribuyentes (RFC) de la persona.
     */
    private String rfc;

    /**
     * Nombre(s) de la persona.
     */
    private String nombre;

    /**
     * Primer apellido de la persona.
     */
    private String primerApellido;

    /**
     * Segundo apellido de la persona.
     */
    private String segundoApellido;
}
