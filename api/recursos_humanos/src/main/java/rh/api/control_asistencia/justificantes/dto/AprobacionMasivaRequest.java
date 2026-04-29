package rh.api.control_asistencia.justificantes.dto;

import lombok.Data;
import rh.core.persistence.model.Justificante;
import java.util.List;

@Data
public class AprobacionMasivaRequest {
    private List<Long> justificanteIds;
    private Justificante.EstatusJustificante estatus;
    private Long usuarioAprobadorId;
}