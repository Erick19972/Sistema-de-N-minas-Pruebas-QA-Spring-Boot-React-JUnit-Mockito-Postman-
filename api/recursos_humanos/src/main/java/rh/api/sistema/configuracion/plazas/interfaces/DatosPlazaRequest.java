package rh.api.sistema.configuracion.plazas.interfaces;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DatosPlazaRequest {

    private String plazaPresupuestal;

    private Integer centroTrabajoId;

    private String cvefed;

    private String puesto;

    private String cat;

    private Double sueldo;

    private Integer hrs;

    private Long empleadoId;

    private Integer estatus;

    private String desde;

    private String hasta;
}
