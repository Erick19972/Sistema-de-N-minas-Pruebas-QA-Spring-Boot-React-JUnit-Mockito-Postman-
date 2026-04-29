package rh.api.sistema.configuracion.nomina_motor_cheques;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rh.api.sistema.configuracion.nomina_motor_calculo.domain.entity.NominaMotorJobStatusEntity;
import rh.api.sistema.configuracion.nomina_motor_calculo.domain.entity.NominaMotorTotalesEntity;
import rh.api.sistema.configuracion.nomina_motor_calculo.repository.NominaMotorJobStatusRepository;
import rh.api.sistema.configuracion.nomina_motor_calculo.repository.NominaMotorTotalesRepository;
import rh.api.sistema.configuracion.nomina_motor_cheques.dto.AsignacionChequeRequest;
import rh.api.sistema.configuracion.nomina_motor_cheques.dto.CancelacionChequeRequest;
import rh.api.sistema.configuracion.nomina_motor_cheques.dto.ChequeResponseDTO;
import rh.api.sistema.configuracion.nomina_motor_cheques.dto.ReasignacionChequeRequest;
import rh.core.persistence.model.NominaMotorChequeEntity;
import rh.core.persistence.model.UsuarioRegistrado;
import rh.core.persistence.repository.NominaMotorChequeRepository;
import rh.core.persistence.repository.UsuariosRegistradosRepository;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class NominaMotorChequesService {

    @Autowired
    private NominaMotorChequeRepository chequeRepository;

    @Autowired
    private NominaMotorJobStatusRepository jobStatusRepository;

    @Autowired
    private UsuariosRegistradosRepository usuariosRepository;

    @Autowired
    private NominaMotorTotalesRepository nominaMotorTotalesRepository;

    @Transactional
    public List<ChequeResponseDTO> getCheques(String rfc, String numeroCheque, Integer numeroQuincena) {
        if (numeroCheque != null && !numeroCheque.isEmpty()) {
            return chequeRepository.findByNumeroChequeContaining(numeroCheque).stream()
                    .map(ChequeResponseDTO::new)
                    .collect(Collectors.toList());
        }

        if (rfc != null && !rfc.isEmpty()) {
            return chequeRepository.findByJobEmpleado_RfcContaining(rfc).stream()
                    .map(ChequeResponseDTO::new)
                    .collect(Collectors.toList());
        }

        if (numeroQuincena != null) {
            return chequeRepository.findByJobStatus_NumeroQuincena(numeroQuincena).stream()
                    .map(ChequeResponseDTO::new)
                    .collect(Collectors.toList());
        }

        return Collections.emptyList();
    }

    @Transactional
    public ChequeResponseDTO asignarCheque(AsignacionChequeRequest request) {
        NominaMotorJobStatusEntity jobStatus = jobStatusRepository.findById(request.getJobStatusId())
                .orElseThrow(
                        () -> new RuntimeException("JobStatus no encontrado con el id: " + request.getJobStatusId()));

        UsuarioRegistrado usuario = usuariosRepository.findById(request.getUsuarioId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con el id: " + request.getUsuarioId()));

        NominaMotorTotalesEntity jobEmpleado = nominaMotorTotalesRepository.findById(request.getJobEmpleadoId())
                .orElseThrow(() -> new RuntimeException(
                        "Registro de pago (jobEmpleado) no encontrado con el id: " + request.getJobEmpleadoId()));

        NominaMotorChequeEntity cheque = new NominaMotorChequeEntity();
        cheque.setNumeroCheque(request.getNumeroCheque());
        cheque.setMonto(request.getMonto());
        cheque.setFecha(request.getFecha());
        cheque.setJobStatus(jobStatus);
        cheque.setStatus(ChequeStatus.ASIGNADO);
        cheque.setUsuarioRegistra(usuario);
        cheque.setJobEmpleado(jobEmpleado);

        NominaMotorChequeEntity chequeGuardado = chequeRepository.save(cheque);

        return new ChequeResponseDTO(chequeGuardado);
    }

    @Transactional
    public ChequeResponseDTO reasignarCheque(Long chequeId, ReasignacionChequeRequest request) {
        NominaMotorChequeEntity chequeAnterior = chequeRepository.findById(chequeId)
                .orElseThrow(() -> new RuntimeException("Cheque no encontrado con el id: " + chequeId));

        if (chequeAnterior.getStatus() != ChequeStatus.ASIGNADO) {
            throw new IllegalStateException("Solo se pueden reasignar cheques con estado ASIGNADO.");
        }

        UsuarioRegistrado usuario = usuariosRepository.findById(request.getUsuarioId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con el id: " + request.getUsuarioId()));

        chequeAnterior.setStatus(ChequeStatus.REASIGNADO);

        NominaMotorChequeEntity nuevoCheque = new NominaMotorChequeEntity();
        nuevoCheque.setNumeroCheque(request.getNuevoNumeroCheque());
        nuevoCheque.setMonto(request.getNuevoMonto());
        nuevoCheque.setFecha(request.getNuevaFecha());
        nuevoCheque.setJobStatus(chequeAnterior.getJobStatus());
        nuevoCheque.setStatus(ChequeStatus.ASIGNADO);
        nuevoCheque.setUsuarioRegistra(usuario);

        if (request.getJobEmpleadoId() != null) {
            NominaMotorTotalesEntity nuevoJobEmpleado = nominaMotorTotalesRepository
                    .findById(request.getJobEmpleadoId())
                    .orElseThrow(() -> new RuntimeException(
                            "Registro de pago (jobEmpleado) no encontrado con el id: " + request.getJobEmpleadoId()));
            nuevoCheque.setJobEmpleado(nuevoJobEmpleado);
        } else {
            nuevoCheque.setJobEmpleado(chequeAnterior.getJobEmpleado());
        }

        NominaMotorChequeEntity nuevoChequeGuardado = chequeRepository.save(nuevoCheque);
        chequeAnterior.setChequeReasignado(nuevoChequeGuardado);
        chequeRepository.save(chequeAnterior);

        return new ChequeResponseDTO(nuevoChequeGuardado);
    }

    @Transactional
    public ChequeResponseDTO cancelarCheque(Long chequeId, CancelacionChequeRequest request) {
        NominaMotorChequeEntity cheque = chequeRepository.findById(chequeId)
                .orElseThrow(() -> new RuntimeException("Cheque no encontrado con el id: " + chequeId));

        if (cheque.getStatus() == ChequeStatus.CANCELADO) {
            throw new IllegalStateException("El cheque ya ha sido cancelado.");
        }

        UsuarioRegistrado usuario = usuariosRepository.findById(request.getUsuarioId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con el id: " + request.getUsuarioId()));

        cheque.setStatus(ChequeStatus.CANCELADO);
        cheque.setUsuarioCancela(usuario);
        cheque.setFechaCancelacion(LocalDateTime.now());

        NominaMotorChequeEntity chequeGuardado = chequeRepository.save(cheque);
        return new ChequeResponseDTO(chequeGuardado);
    }
}