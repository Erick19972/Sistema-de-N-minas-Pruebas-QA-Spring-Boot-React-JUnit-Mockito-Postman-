package rh.api.control_asistencia.justificantes;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rh.api.control_asistencia.justificantes.dto.AprobacionMasivaRequest;
import rh.api.control_asistencia.justificantes.dto.AprobacionRequest;
import rh.api.control_asistencia.justificantes.dto.CreacionMasivaRequest;
import rh.api.control_asistencia.justificantes.dto.JustificanteDTO;
import rh.api.control_asistencia.justificantes.dto.JustificanteRequest;
import rh.api.control_asistencia.justificantes.dto.RechazoRequest;

import java.util.List;

@CrossOrigin(origins = "${cors.allowed-origins}")
@RestController
@RequestMapping("/api/justificantes")
@RequiredArgsConstructor
public class JustificanteController {

    private final JustificanteService justificanteService;

    @GetMapping
    public ResponseEntity<List<JustificanteDTO>> getAll() {
        return ResponseEntity.ok(justificanteService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<JustificanteDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(justificanteService.findById(id));
    }

    @PostMapping
    public ResponseEntity<JustificanteDTO> create(@RequestBody JustificanteRequest request) {
        return ResponseEntity.ok(justificanteService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<JustificanteDTO> update(@PathVariable Long id, @RequestBody JustificanteRequest request) {
        return ResponseEntity.ok(justificanteService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        justificanteService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/masivo")
    public ResponseEntity<List<JustificanteDTO>> createMasivo(@RequestBody CreacionMasivaRequest request) {
        return ResponseEntity.ok(justificanteService.createMasivo(request));
    }

    @PostMapping("/{id}/aprobar")
    public ResponseEntity<JustificanteDTO> aprobar(@PathVariable Long id, @RequestBody AprobacionRequest request) {
        return ResponseEntity.ok(justificanteService.aprobar(id, request));
    }

    @PostMapping("/{id}/rechazar")
    public ResponseEntity<JustificanteDTO> rechazar(@PathVariable Long id, @RequestBody RechazoRequest request) {
        return ResponseEntity.ok(justificanteService.rechazar(id, request));
    }

    @PostMapping("/aprobar-masivo")
    public ResponseEntity<List<JustificanteDTO>> aprobarMasivo(@RequestBody AprobacionMasivaRequest request) {
        return ResponseEntity.ok(justificanteService.aprobarMasivo(request));
    }

    @GetMapping("/empleado/{id}")
    public ResponseEntity<Page<JustificanteDTO>> getByEmpleadoId(@PathVariable Integer id, Pageable pageable) {
        return ResponseEntity.ok(justificanteService.findByEmpleadoId(id, pageable));
    }
}