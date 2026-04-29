package rh.api.sistema.configuracion.asistencias.DTOs;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class RegistroAsistenciaRequest {

    @NotNull(message = "idEmpleado es obligatorio.")
    private Integer idEmpleado;

    @Size(max = 50, message = "numeroEmpleado no debe exceder 50 caracteres.")
    private String numeroEmpleado;

    @NotNull(message = "fechaInicio es obligatoria.")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate fechaInicio;

    @NotNull(message = "fechaFin es obligatoria.")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate fechaFin;
    
    @NotNull(message = "horaInicio es obligatoria.")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "HH:mm:ss")
    private LocalTime horaInicio;

    @NotNull(message = "horaFin es obligatoria.")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "HH:mm:ss")
    private LocalTime horaFin;

    @NotNull(message = "tipoAsistenciaId es obligatorio.")
    private Integer tipoAsistenciaId;

    @NotNull(message = "tipoRegistro es obligatorio.")
    private String tipoRegistro;
    
    @Size(max = 255, message = "El motivo no debe exceder 255 caracteres.")
    private String motivo;

    @Size(max = 500, message = "La descripción no debe exceder 500 caracteres.")
    private String descripcion;
}