package rh.api.sistema.configuracion.nomina_motor_cheques.dto;

import lombok.Data;
import rh.api.sistema.configuracion.nomina_motor_calculo.domain.entity.NominaMotorTotalesEntity;
import rh.api.sistema.configuracion.nomina_motor_cheques.ChequeStatus;
import rh.core.persistence.model.NominaMotorChequeEntity;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class ChequeResponseDTO {

    private Long id;
    private String numeroCheque;
    private BigDecimal monto;
    private LocalDate fecha;
    private ChequeStatus status;
    private JobStatusResponseDTO jobStatus;
    private UsuarioResponseDTO usuarioRegistra;
    private UsuarioResponseDTO usuarioCancela;
    private Long chequeReasignadoId;
    private EmpleadoChequeDTO empleado;

    public ChequeResponseDTO(NominaMotorChequeEntity cheque) {
        this.id = cheque.getId();
        this.numeroCheque = cheque.getNumeroCheque();
        this.monto = cheque.getMonto();
        this.fecha = cheque.getFecha();
        this.status = cheque.getStatus();
        this.jobStatus = new JobStatusResponseDTO(cheque.getJobStatus());
        this.usuarioRegistra = new UsuarioResponseDTO(cheque.getUsuarioRegistra());

        if (cheque.getUsuarioCancela() != null) {
            this.usuarioCancela = new UsuarioResponseDTO(cheque.getUsuarioCancela());
        }
        if (cheque.getChequeReasignado() != null) {
            this.chequeReasignadoId = cheque.getChequeReasignado().getId();
        }
        if (cheque.getJobEmpleado() != null) {
            this.empleado = new EmpleadoChequeDTO(cheque.getJobEmpleado());
        }
    }

    @Data
    public static class EmpleadoChequeDTO {
        private Long id;
        private String rfc;
        private String nombreCompleto;

         public EmpleadoChequeDTO(NominaMotorTotalesEntity totales) {
            this.id = totales.getId();
            this.rfc = totales.getRfc();
            this.nombreCompleto = totales.getNombre() + " " + totales.getPrimerApellido() + " " + totales.getSegundoApellido();
        }
    }
}