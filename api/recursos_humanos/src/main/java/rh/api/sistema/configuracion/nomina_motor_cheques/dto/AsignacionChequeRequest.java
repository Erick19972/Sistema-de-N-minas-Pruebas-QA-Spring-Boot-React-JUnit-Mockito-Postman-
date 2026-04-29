package rh.api.sistema.configuracion.nomina_motor_cheques.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.*;

@Data
public class AsignacionChequeRequest {

    private String numeroCheque;
    private BigDecimal monto;
    private LocalDate fecha;
    private String jobStatusId;
    private Long usuarioId;
    private Long jobEmpleadoId;
}