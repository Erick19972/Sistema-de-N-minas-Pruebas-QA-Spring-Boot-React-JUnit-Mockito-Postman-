package rh.api.sistema.configuracion.asistencias.DTOs;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.Date;

@Data
public class DiasFestivoRequest {

    @NotBlank(message = "El nombre es obligatorio.")
    @Size(max = 150, message = "El nombre no debe exceder 150 caracteres.")
    private String nombre;

    @NotNull(message = "La fecha es obligatoria.")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private Date fecha;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private Date fechaFin;

    @NotNull(message = "El periodo es obligatorio.")
    private Integer periodo;

    private String color;
}
