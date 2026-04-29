package rh.api.sistema.configuracion.tramiteEmpleado;

import lombok.Data;

@Data
public class AsignaPlazaTramiteRequest {

    private String folio;
    private Long idRegistroEmpleado;
    private Integer idTramiteEmpleado;
    private String rfc;
    private Long plazaNominasId;
    private Long plazaCapitalHumanoId;

}
