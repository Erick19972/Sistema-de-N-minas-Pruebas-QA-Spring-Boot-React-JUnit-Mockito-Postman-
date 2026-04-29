package rh.api.sistema.configuracion.empleado.interfaces;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

@Getter
@Setter
public class MovimientoEmpleadoDTO {
    private Integer idNumeroEmpleado;
    private Integer idTipoMovimiento;
    private LocalDate fechaAplicacion;
    private String estado;
    private Integer usuarioRegistro;
}
