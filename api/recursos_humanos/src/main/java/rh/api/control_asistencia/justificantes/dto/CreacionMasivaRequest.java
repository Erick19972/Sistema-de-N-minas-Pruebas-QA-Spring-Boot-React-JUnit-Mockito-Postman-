package rh.api.control_asistencia.justificantes.dto;

import lombok.Data;
import java.util.List;

@Data
public class CreacionMasivaRequest {
    private List<JustificanteRequest> justificantes;
}