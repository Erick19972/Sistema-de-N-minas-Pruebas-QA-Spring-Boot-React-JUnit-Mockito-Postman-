package rh.api.control_asistencia.justificantes.dto;

import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
public class JustificanteRequest {
    private Long empleadoId;
    private Long tipoJustificanteId;
    private Long documentoAdicionalId;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private String motivo;
    private Long usuarioCreadorId;
    private String horaInicio;
    private String horaFin;
}