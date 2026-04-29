package rh.api.control_asistencia.justificantes.dto;

import lombok.Data;
import rh.core.persistence.model.Justificante;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class JustificanteDTO {
    private Long id;
    private Long empleadoId;
    private String nombreEmpleado;
    private Long tipoJustificanteId;
    private String tipoJustificanteNombre;
    private Long documentoAdicionalId;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private String motivo;
    private String motivoRechazo;
    private Justificante.EstatusJustificante estatus;
}