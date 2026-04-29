package rh.api.sistema.configuracion.empleado.dto;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;
import java.time.LocalDate;

@Getter
@Setter
public class PermisoLicenciaDTO {
    private Long id;
    private Integer empleadoId;
    private String tipoPermiso;
    private LocalDateTime fechaSolicitud;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private String status;
    private String motivo;
    private String observaciones;
    private String nombreEmpleado;  
    private String numeroEmpleado; 
}
