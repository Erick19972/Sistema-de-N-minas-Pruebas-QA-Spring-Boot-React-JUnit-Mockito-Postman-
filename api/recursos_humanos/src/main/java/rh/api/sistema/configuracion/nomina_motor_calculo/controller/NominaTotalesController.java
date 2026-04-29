package rh.api.sistema.configuracion.nomina_motor_calculo.controller;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.NominaStatus;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.FiltrosBusquedaRequest;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.NominaMotorTotalesDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.TotalesAgrupadosDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.service.NominaMotorTotalesService;

@CrossOrigin(origins = "${cors.allowed-origins}")
@RestController
@RequestMapping("/api/nomina/totales")
@RequiredArgsConstructor
@Slf4j
public class NominaTotalesController {

    private final NominaMotorTotalesService nominaMotorTotalesService;

    @GetMapping("/job/{jobId}")
    public ResponseEntity<List<NominaMotorTotalesDTO>> consultarTotalesPorJobId(@PathVariable String jobId) {
        List<NominaMotorTotalesDTO> totales = nominaMotorTotalesService.findAllByJobId(jobId);
        if (totales.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(totales);
    }

    @GetMapping("/job/{jobId}/conceptos")
    public ResponseEntity<List<TotalesAgrupadosDTO>> consultarTotalesConceptosPorJobId(@PathVariable String jobId) {
        List<TotalesAgrupadosDTO> totales = nominaMotorTotalesService.findTotalsGroupedByCveEstatal(jobId);
        if (totales.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(totales);
    }

    @PostMapping("/buscar")
    public ResponseEntity<?> buscarPorFiltros(@RequestBody FiltrosBusquedaRequest request,
            @PageableDefault(size = 20, page = 0) Pageable pageable) {


        Page<NominaMotorTotalesDTO> resultado = nominaMotorTotalesService.buscarPorFiltros(request, pageable);
        if (resultado.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(resultado);
    }

    /* Actualización: TOTALES */

    @PutMapping("/status/{id}")
    public ResponseEntity<?> actualizarTotalesById(@PathVariable Long id,
            @RequestBody @Valid UpdateSingleRequest req,
            BindingResult bindingResult) {
        return procesarActualizacionSingle(req,bindingResult,
                status -> nominaMotorTotalesService.actualizarStatusTotales(id, status));

    }

    @PutMapping("/status")
    public ResponseEntity<?> actualizarTotalesBatch(@RequestBody @Valid UpdateBatchRequest req,
        BindingResult bindingResult) {
        return procesarActualizacionBatch(req,bindingResult,
                (ids, status) -> nominaMotorTotalesService.actualizarStatusTotales(ids, status));
    }

    @PutMapping("/status/job/{jobId}")
    public ResponseEntity<?> actualizarTotalesPorJobId(@PathVariable String jobId,
            @RequestBody @Valid UpdateSingleRequest req,
            BindingResult bindingResult) {
        return procesarActualizacionSingle(req, bindingResult,
                status -> nominaMotorTotalesService.actualizarStatusTotalesPorJobId(jobId, status));
    }

    /* Actualización: TOTALES CONCEPTOS */

    @PutMapping("/conceptos/status/{id}")
    public ResponseEntity<?> actualizarConceptosById(@PathVariable Long id,
            @RequestBody @Valid UpdateSingleRequest req,
            BindingResult bindingResult) {
        return procesarActualizacionSingle(req,bindingResult,
                status -> nominaMotorTotalesService.actualizarStatusConceptos(id, status));
    }

    @PutMapping("/conceptos/status")
    public ResponseEntity<?> actualizarConceptosBatch(@RequestBody @Valid UpdateBatchRequest req,
        BindingResult bindingResult) {
        return procesarActualizacionBatch(req,bindingResult,
                (ids, status) -> nominaMotorTotalesService.actualizarStatusConceptos(ids, status));
    }


    @PutMapping("/conceptos/status/job/{jobId}")
    public ResponseEntity<?> actualizarConceptosPorJobId(@PathVariable String jobId,
            @RequestBody @Valid UpdateSingleRequest req,
            BindingResult bindingResult) {
        return procesarActualizacionSingle(req, bindingResult,
                status -> nominaMotorTotalesService.actualizarStatusConceptosPorJobId(jobId, status));
    }
    
    /* Metodos reutilizables */
    private ResponseEntity<?> procesarActualizacionSingle(UpdateSingleRequest req,
            BindingResult bindingResult,
            Function<NominaStatus, Integer> actualizador) {
        if (bindingResult.hasErrors()) {
            Map<String, String> errores = new HashMap<>();
            bindingResult.getFieldErrors().forEach(error -> errores.put(error.getField(), error.getDefaultMessage()));
            return ResponseEntity.badRequest().body(Map.of(
                    "code", "VALIDATION_ERROR",
                    "fields", errores));
        }

        try {
            NominaStatus status = NominaStatus.from(req.status());
            int updated = actualizador.apply(status);
            return ResponseEntity.ok(new UpdateResponse(updated));
        } catch (IllegalArgumentException ex) {
            return enumInvalidError(ex.getMessage());
        }
    }

    private ResponseEntity<?> procesarActualizacionBatch(UpdateBatchRequest req,
            BindingResult bindingResult,
            BiFunction<Collection<Long>, NominaStatus, Integer> actualizador) {
        if (bindingResult.hasErrors()) {
            Map<String, String> errores = new HashMap<>();
            bindingResult.getFieldErrors().forEach(error -> errores.put(error.getField(), error.getDefaultMessage()));
            return ResponseEntity.badRequest().body(Map.of(
                    "code", "VALIDATION_ERROR",
                    "fields", errores));
        }

        try {
            NominaStatus status = NominaStatus.from(req.status());
            int updated = actualizador.apply(req.ids(), status);
            return ResponseEntity.ok(new UpdateResponse(updated));
        } catch (IllegalArgumentException ex) {
            return enumInvalidError(ex.getMessage());
        }
    }

    private ResponseEntity<?> enumInvalidError(String message) {
        return ResponseEntity.badRequest().body(Map.of(
                "code", "ENUM_INVALID",
                "message", message));
    }

    public record UpdateSingleRequest(
        @NotEmpty(message = "no puede ser vacío") String status) {
    }

    public record UpdateBatchRequest(
            @NotEmpty(message = "no puede ser vacío") String status,
            @NotEmpty(message = "no puede ser vacío") Collection<Long> ids) {
    }

    public record UpdateResponse(int filasActualizadas) {
    }

}
