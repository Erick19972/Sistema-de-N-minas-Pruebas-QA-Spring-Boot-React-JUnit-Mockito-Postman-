package rh.api.sistema.configuracion.nomina_motor_calculo.controller;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.BlockingQueue;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.BusinessJobStatus;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.ErrorCodes;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.JobStatus;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.NominaConstants;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoNomina;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.EmpleadoNominaDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.NominaJobDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.NominaMotorJobStatusDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.NominaMotorTipoTabuladorDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.ProcesarNominaEmpleadosRequestDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.ProcesarNominaRequestDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.service.NominaMotorJobEmpleadoService;
import rh.api.sistema.configuracion.nomina_motor_calculo.service.NominaMotorJobStatusService;
import rh.api.sistema.configuracion.nomina_motor_calculo.service.NominaMotorTipoTabuladorService;
import rh.api.sistema.configuracion.nomina_motor_calculo.service.NominaReprocesarService;


@CrossOrigin(origins = "${cors.allowed-origins}")
@RestController
@RequestMapping("/api/nomina")
@RequiredArgsConstructor
@Slf4j
public class NominaController {

    private final BlockingQueue<NominaJobDTO> nominaQueue;

    private final NominaMotorJobStatusService jobStatusService;


    private final NominaMotorJobEmpleadoService nominaMotorJobEmpleadoService;

    private final NominaReprocesarService nominaReprocesarService;

    private final NominaMotorTipoTabuladorService nominaMotorTipoTabuladorService;
    public record EmpKey(Long idEmpleado, Long idPlaza) {
    }

    @PostMapping("/procesar-lote")
    public ResponseEntity<?> procesarLote(
            @Valid @RequestBody ProcesarNominaRequestDTO request,
            BindingResult bindingResult) {

        // Validación de errores en campos del DTO
        if (bindingResult.hasErrors()) {
            List<String> errores = bindingResult.getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.toList());
            return ResponseEntity.badRequest().body(Map.of(
                    "code", ErrorCodes.VALIDATION_ERROR,
                    "fields", errores
            ));
        }


        List<EmpleadoNominaDTO> empleados = request.getEmpleados();

        Set<EmpKey> uniqueKeys = new HashSet<>();
        List<EmpleadoNominaDTO> empleadosUnicos = empleados.stream()
                .filter(e -> uniqueKeys.add(new EmpKey(e.getIdEmpleado(), e.getIdPlaza())))
                .collect(Collectors.toList());

        if (empleadosUnicos == null || empleadosUnicos.isEmpty())
                return ResponseEntity.badRequest().body(Map.of(
                    "code", ErrorCodes.EMPTY_EMPLOYEES,
                    "message", "La lista de empleados está vacía o no contiene combinaciones únicas de empleado y plaza."
                ));

        if (empleadosUnicos.size() > NominaConstants.MAXIMO_REGISTROS_PERMITIDOS)
            return ResponseEntity.badRequest().body(Map.of(
                "code", ErrorCodes.EMPLOYEE_LIMIT_EXCEEDED,
                "message", String.format("El número de empleados (%d) excede el máximo permitido (%d).",
                                         empleadosUnicos.size(),
                                         NominaConstants.MAXIMO_REGISTROS_PERMITIDOS)
            ));

        // Validar tabuladorNombreId
        NominaMotorTipoTabuladorDTO tabulador;
        try {
            tabulador = nominaMotorTipoTabuladorService.obtenerPorId(request.getTabuladorNombreId());
        } catch (EntityNotFoundException e) {
            return ResponseEntity.badRequest().body(Map.of(
                "code", ErrorCodes.INVALID_TABULADOR,
                "message", String.format("No se encontró un tabulador con id=%d", request.getTabuladorNombreId())
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of(
                "code", ErrorCodes.UNEXPECTED_ERROR_TABULADOR,
                "message", "Error inesperado al validar el tabulador."
            ));
        }

        TipoNomina tipoNomina;
        try {
            tipoNomina = TipoNomina.valueOf(request.getTipoNomina().toUpperCase());
        } catch (IllegalArgumentException | NullPointerException e) {
            return ResponseEntity.badRequest().body(Map.of(
                "code", ErrorCodes.INVALID_TIPO_NOMINA,
                "message", "El tipo de nómina proporcionado es inválido o no está definido."
            ));
        }

        String jobId = UUID.randomUUID().toString();
        log.debug("JOB ID {}", jobId);

        // Calcular la cantidad de sublotes
        int batchSize = NominaConstants.TAMANIO_SUBLOTE; // Por ejemplo, 1000
        int totalBatches = (int) Math.ceil((double) empleadosUnicos.size() / batchSize);

        // Crear el job principal en BD con los campos requeridos y el total de sublotes
        NominaMotorJobStatusDTO jobStatus = jobStatusService.createJob(
                jobId,
                request.getNumeroQuincena(),
                tipoNomina,
                request.getDescripcion(),
                totalBatches,
                tabulador);


        // Dividir y encolar sublotes
        for (int i = 0; i < empleadosUnicos.size(); i += batchSize) {
            List<EmpleadoNominaDTO> subEmpleados = empleadosUnicos.subList(i,
                    Math.min(i + batchSize, empleadosUnicos.size()));
            String subJobId = jobId + "-sub" + (i / batchSize + 1);

            jobStatusService.createSubJob(subJobId, jobId);

            NominaJobDTO subJob = new NominaJobDTO(jobId, subEmpleados, subJobId, request.getNumeroQuincena(),
                    tipoNomina,false,tabulador);
            try {
                nominaQueue.put(subJob);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                jobStatusService.refreshMainJobStatus(jobId);
                jobStatus.setStatus(JobStatus.ERROR);
                jobStatus.setMessage("Error al encolar el sublote");
                return ResponseEntity.internalServerError().body(jobStatus);
            }
        }
        return ResponseEntity.accepted().body(jobStatus);
    }

    @GetMapping("/job-status/{jobId}")
    public ResponseEntity<NominaMotorJobStatusDTO> jobStatus(@PathVariable String jobId) {
        NominaMotorJobStatusDTO dto = jobStatusService.getJobStatus(jobId);
        if (dto == null)
            return ResponseEntity.noContent().build();
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/job-status")
    public ResponseEntity<Page<NominaMotorJobStatusDTO>> getAllJobStatuses(Pageable pageable,
                                                                           @RequestParam(required = false) String bussinessStatus) {
        if(bussinessStatus == null) {
            Page<NominaMotorJobStatusDTO> page = jobStatusService.getAllJobStatuses(pageable);
            return ResponseEntity.ok(page);
        }else{
            Page<NominaMotorJobStatusDTO> page = jobStatusService.getAllJobByStatus(pageable,bussinessStatus);
            return ResponseEntity.ok(page);
        }
    }

    @PutMapping("/procesar-lote/{jobId}")
    public ResponseEntity<?> reprocesarLotePorJobId(
            @PathVariable String jobId) {
        try {
            NominaMotorJobStatusDTO jobStatus = jobStatusService.getJobStatus(jobId);

            if (jobStatus == null) {
                return ResponseEntity.noContent().build();
            }

            if (jobStatus.getBusinessJobStatus() != BusinessJobStatus.PRE_NOMINA
                && jobStatus.getBusinessJobStatus() != BusinessJobStatus.CANCELADA) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                        "code", ErrorCodes.INVALID_JOB_STATUS,
                        "message", String.format("El job %s no puede reprocesarse porque está en estado %s.",
                                jobId, jobStatus.getBusinessJobStatus())
                    ));
            }
            int empleados = nominaMotorJobEmpleadoService.countEmpleadosByJobId(jobId);

            if (empleados == 0) {
                return ResponseEntity.badRequest().body(Map.of(
                    "code", ErrorCodes.NO_EMPLOYEES_TO_REPROCESS,
                    "message", "Ninguno de los empleados/plazas proporcionados existe en el job especificado."
                ));
            }

            NominaMotorTipoTabuladorDTO tabulador;
            try {
                tabulador = nominaMotorTipoTabuladorService.obtenerPorId(jobStatus.getTabuladorNombreId());
            } catch (EntityNotFoundException e) {
                return ResponseEntity.badRequest().body(Map.of(
                    "code", ErrorCodes.INVALID_TABULADOR,
                    "message", String.format("No se encontró un tabulador con id=%d", jobStatus.getTabuladorNombreId())
                ));
            } catch (Exception e) {
                return ResponseEntity.internalServerError().body(Map.of(
                    "code", ErrorCodes.UNEXPECTED_ERROR_TABULADOR,
                    "message", "Error inesperado al validar el tabulador."
                ));
            }

            int batchSize = NominaConstants.TAMANIO_SUBLOTE;
            int totalBatches = (int) Math.ceil((double) empleados / batchSize);

            jobStatus = jobStatusService.reprocesarJob(jobStatus, totalBatches);

            nominaReprocesarService.reprocesarNominaByJobIdAsync(jobStatus,tabulador);


            return ResponseEntity.accepted().body(jobStatus);
        } catch (Exception ex) {
            // Opcional: loggea el error
            ex.printStackTrace();
            // Opcional: puedes setear un mensaje de error en un DTO
            NominaMotorJobStatusDTO errorStatus = new NominaMotorJobStatusDTO();
            errorStatus.setStatus(JobStatus.ERROR);
            errorStatus.setMessage("Ocurrió un error inesperado al reprocesar el lote: " + ex.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorStatus);
        }
    }

    @PatchMapping("/procesar-empleados/{jobId}")
    public ResponseEntity<?> reprocesarEmpleados(
            @PathVariable String jobId,
            @Valid @RequestBody ProcesarNominaEmpleadosRequestDTO request,
            BindingResult bindingResult) {

        // Validación de errores en campos del DTO
        if (bindingResult.hasErrors()) {
            List<String> errores = bindingResult.getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.toList());
            return ResponseEntity.badRequest().body(Map.of(
                    "code", ErrorCodes.VALIDATION_ERROR,
                    "fields", errores
            ));
        }

        List<EmpleadoNominaDTO> empleados = request.getEmpleados();

        Set<EmpKey> uniqueKeys = new HashSet<>();
        List<EmpleadoNominaDTO> empleadosUnicos = empleados.stream()
                .filter(e -> uniqueKeys.add(new EmpKey(e.getIdEmpleado(), e.getIdPlaza())))
                .collect(Collectors.toList());

        if (empleadosUnicos == null || empleadosUnicos.isEmpty())
                return ResponseEntity.badRequest().body(Map.of(
                    "code", ErrorCodes.EMPTY_EMPLOYEES,
                    "message", "La lista de empleados está vacía o no contiene combinaciones únicas de empleado y plaza."
                ));

        if (empleadosUnicos.size() > NominaConstants.MAXIMO_REGISTROS_PERMITIDOS_REPROCESO)
            return ResponseEntity.badRequest().body(Map.of(
                "code", ErrorCodes.EMPLOYEE_LIMIT_EXCEEDED,
                "message", String.format("El número de empleados (%d) excede el máximo permitido (%d).",
                                         empleadosUnicos.size(),
                                         NominaConstants.MAXIMO_REGISTROS_PERMITIDOS_REPROCESO)
            ));

        
            NominaMotorJobStatusDTO jobStatus = jobStatusService.getJobStatus(jobId);

            if (jobStatus == null) {
                return ResponseEntity.noContent().build();
            }

            if (jobStatus.getBusinessJobStatus() != BusinessJobStatus.PRE_NOMINA
                && jobStatus.getBusinessJobStatus() != BusinessJobStatus.CANCELADA) {
                    return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                            "code", ErrorCodes.INVALID_JOB_STATUS,
                            "message", String.format("El job %s no puede reprocesarse porque está en estado %s.",
                                    jobId, jobStatus.getBusinessJobStatus())
                        ));
            }
            int empleadosReprocesar = nominaMotorJobEmpleadoService.countReprocesoEmpleados(jobId, empleadosUnicos);
            if (empleadosReprocesar == 0) {
                return ResponseEntity.badRequest().body(Map.of(
                    "code", ErrorCodes.NO_EMPLOYEES_TO_REPROCESS,
                    "message", "Ninguno de los empleados/plazas proporcionados existe en el job especificado."
                ));
            }

            NominaMotorTipoTabuladorDTO tabulador;
            try {
                tabulador = nominaMotorTipoTabuladorService.obtenerPorId(jobStatus.getTabuladorNombreId());
            } catch (EntityNotFoundException e) {
                return ResponseEntity.badRequest().body(Map.of(
                    "code", ErrorCodes.INVALID_TABULADOR,
                    "message", String.format("No se encontró un tabulador con id=%d", jobStatus.getTabuladorNombreId())
                ));
            } catch (Exception e) {
                return ResponseEntity.internalServerError().body(Map.of(
                    "code", ErrorCodes.UNEXPECTED_ERROR_TABULADOR,
                    "message", "Error inesperado al validar el tabulador."
                ));
            }


        try {
            int batchSize = NominaConstants.TAMANIO_SUBLOTE;
            int totalBatches = (int) Math.ceil((double) empleadosReprocesar / batchSize);

            jobStatus = jobStatusService.reprocesarJob(jobStatus, totalBatches);

            nominaReprocesarService.reprocesarEmpleadosNominaByJobIdAsync(jobStatus,tabulador,empleadosUnicos);


            return ResponseEntity.accepted().body(jobStatus);
        } catch (Exception ex) {
            // Opcional: loggea el error
            ex.printStackTrace();
            // Opcional: puedes setear un mensaje de error en un DTO
            NominaMotorJobStatusDTO errorStatus = new NominaMotorJobStatusDTO();
            errorStatus.setStatus(JobStatus.ERROR);
            errorStatus.setMessage("Ocurrió un error inesperado al reprocesar el lote: " + ex.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorStatus);
        }
    }
}