package rh.api.sistema.configuracion.movimientos;

import lombok.Data;

@Data
public class AplicaMovimientosRequest {

    private String folio;
    private Long idRegistroEmpleado;
    private Integer idTramiteEmpleado;
    private String rfc;

}
