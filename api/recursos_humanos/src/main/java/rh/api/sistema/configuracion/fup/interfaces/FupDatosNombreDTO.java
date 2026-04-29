package rh.api.sistema.configuracion.fup.interfaces;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class FupDatosNombreDTO {

    private String nombre;

    private String PrimerApellido;

    private String SegundoApellido;

    private Integer filiacionId;

}
