package rh.api.sistema.configuracion.nomina_motor_calculo.dto;

import java.util.List;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ProcesarNominaRequestDTO {
    @NotNull(message = "El número de quincena es obligatorio")
    @Min(value = 202401, message = "El número de quincena debe ser igual o mayor a 190001")
    @Max(value = 209924, message = "El número de quincena debe ser igual o menor a 209924")
    private Integer numeroQuincena;

    @NotBlank(message = "El tipo de nómina es obligatorio")
    @Pattern(regexp = "ORDINARIA",
        message = "El tipo de nómina debe ser ORDINARIA o EXTRAORDINARIA")
    private String tipoNomina;

    @NotBlank(message = "La descripcion es obligatoria")
    @Size(max = 255, message = "La descripción no debe exceder los 255 caracteres")
    private String descripcion;

    @NotNull(message = "El número de tabulador es obligatorio")
    private Long tabuladorNombreId;

    private List<EmpleadoNominaDTO> empleados;
}
