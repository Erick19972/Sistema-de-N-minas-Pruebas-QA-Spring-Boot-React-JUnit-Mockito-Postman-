package rh.api.sistema.configuracion.personas;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import rh.core.persistence.model.TipoPersona;

@Getter
@Setter
@ToString
public class Persona {

    private Integer idPersona;
    private String rfc;
    private String nombre;
    private TipoPersona tipoPersona;
    private Contacto contacto;

}
