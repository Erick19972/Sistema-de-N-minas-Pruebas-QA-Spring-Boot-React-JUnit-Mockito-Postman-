package rh.api.sistema.configuracion.incapacidades;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rh.core.persistence.model.IncapacidadesEntity;

import java.util.Date;

@CrossOrigin(origins = "${cors.allowed-origins}")
@RestController
@RequestMapping("/incapacidades")
@Tag(name = "Incapacidades")
@Slf4j
public class IncapacidadesController {

    @Autowired
    private IncapacidadesService service;

    @PostMapping
    @Operation(summary = "Crear una nueva incapacidad")
    public ResponseEntity<?> crear(@RequestBody IncapacidadesEntity body) {
        return service.crear(body);
    }

    @PutMapping
    @Operation(summary = "Actualizar una incapacidad existente")
    public ResponseEntity<?> actualizar(@RequestBody IncapacidadesEntity body) {
        return service.actualizar(body);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar una incapacidad por su ID")
    public ResponseEntity<?> eliminar(@PathVariable Integer id) {
        return service.eliminar(id);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener una incapacidad por su ID")
    public ResponseEntity<?> obtenerPorId(@PathVariable Integer id) {
        return service.obtenerPorId(id);
    }

    /**
     * Filtros soportados:
     * - empleadoTitularId
     * - empleadoInterinoId
     * - claveCCT
     * - desde (yyyy-MM-dd) y hasta (yyyy-MM-dd)
     */
    @GetMapping
    @Operation(summary = "Listar incapacidades con filtros opcionales")
    public ResponseEntity<?> listarFiltrado(
            @RequestParam(required = false) Integer empleadoTitularId,
            @RequestParam(required = false) Integer empleadoInterinoId,
            @RequestParam(required = false) String claveCCT,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date desde,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date hasta,
            @RequestParam(required = false) Boolean solapado
    ) {
        return service.listarFiltrado(empleadoTitularId, empleadoInterinoId, claveCCT, desde, hasta, solapado);
    }

}
