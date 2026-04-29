package rh.api.sistema.configuracion.nomina_motor_calculo.controller;


import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.BusinessJobStatus;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TimbradoStatus;
import rh.api.sistema.configuracion.nomina_motor_calculo.service.NominaMotorJobStatusService;

@CrossOrigin(origins = "${cors.allowed-origins}")
@RestController
@RequestMapping("/api/nomina-jobs")
@RequiredArgsConstructor
@Slf4j
public class NominaJobStatusController {

    private final NominaMotorJobStatusService jobStatusService;



    @PutMapping(value = "/{jobId}/business-status")
    public ResponseEntity<?> updateBusinessStatus(
            @PathVariable @NotBlank @Size(max = 36) String jobId,
            @Valid @RequestBody UpdateBusinessStatusRequest req) {
        log.debug("Actualizando businessStatus de jobId={} a {}", jobId, req.status());
        try {
            var status = BusinessJobStatus.from(req.status()); // tu método normaliza/valida y puede lanzar IAE
            var dto = jobStatusService.updateBusinessStatus(jobId, status);
            return ResponseEntity.ok(dto);
        } catch (EntityNotFoundException ex) {
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException ex) {
            // 400 (Bad Request) es lo correcto para un valor inválido, no 409
            return ResponseEntity.badRequest().body(Map.of(
                    "code", "ENUM_INVALID",
                    "message", ex.getMessage()
            ));
        }
       
  
    }

    @PutMapping(value = "/{jobId}/timbrado-status")
    public ResponseEntity<?> updateTimbradoStatus(
            @PathVariable @NotBlank @Size(max = 36) String jobId,
            @Valid @RequestBody UpdateTimbradoStatusRequest req) {
        log.debug("Actualizando timbradoStatus de jobId={} a {}", jobId, req.status());
        try {
            TimbradoStatus status =TimbradoStatus.from(req.status);
            var dto = jobStatusService.updateTimbradoStatus(jobId, status);
            return  ResponseEntity.ok(dto);
        } catch (EntityNotFoundException ex) {
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of(
                    "code", "ENUM_INVALID",
                    "message", ex.getMessage()
            ));
        }
    }

    @PutMapping(value = "/{jobId}/afectacion-contable")
    public ResponseEntity<?> updateAfectacionContable(
            @PathVariable @NotBlank @Size(max = 36) String jobId,
            @Valid @RequestBody UpdateAfectacionContableRequest req) {
        log.debug("Actualizando afectacionContable de jobId={} a {}", jobId, req.afectacionContable());
        if (req == null || req.afectacionContable() == null) {
            return ResponseEntity.badRequest().body(Map.of(
                    "code", "VALIDATION_ERROR",
                    "fields", Map.of("afectacionContable", "no puede ser nulo")
            ));
        }
        try {
            var dto = jobStatusService.updateAfectacionContable(jobId, req.afectacionContable());
            return  ResponseEntity.ok(dto);
        } catch (EntityNotFoundException ex) {
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of(
                    "code", "ENUM_INVALID",
                    "message", ex.getMessage()
            ));
        }
    }

    // records
    public record UpdateBusinessStatusRequest(
        String status) {
    }

    public record UpdateTimbradoStatusRequest(
        String status) {
    }

    public record UpdateAfectacionContableRequest(
        Boolean afectacionContable) {
    }

}
