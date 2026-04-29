package rh.api.sistema.configuracion.documentos.DTOs;

import lombok.Data;
import java.util.List;

@Data
public class AsignarFirmantesRequest {
    private Integer documentoId;
    private List<Integer> firmanteIds;
}
