package rh.api.sistema.configuracion.nomina_motor_cheques.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.*;

@Data
public class ReasignacionChequeRequest {

    private String nuevoNumeroCheque;
    private BigDecimal nuevoMonto;
    private LocalDate nuevaFecha;
    private Long usuarioId;
    private Long jobEmpleadoId;

}