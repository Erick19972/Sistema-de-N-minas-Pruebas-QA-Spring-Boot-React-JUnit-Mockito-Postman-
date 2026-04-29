package rh.api.control_asistencia.justificantes.dto;

import lombok.Data;
import rh.core.persistence.model.Justificante;

@Data
public class AprobacionRequest {
    private Long usuarioAprobadorId;
    private Justificante.EstatusJustificante estatus;
}