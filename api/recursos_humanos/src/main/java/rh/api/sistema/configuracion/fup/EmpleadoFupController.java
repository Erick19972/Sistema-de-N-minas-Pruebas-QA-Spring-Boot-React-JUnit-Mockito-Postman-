package rh.api.sistema.configuracion.fup;

import io.swagger.v3.oas.annotations.Operation;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rh.api.sistema.configuracion.fup.interfaces.ClaveFederalProjection;
import rh.api.sistema.configuracion.fup.interfaces.EmpleadoFupDTO;

import java.util.List;

@CrossOrigin(origins = "${cors.allowed-origins}") 
@RestController
@RequestMapping("/api/empleadoFup")
@AllArgsConstructor
public class EmpleadoFupController {

    @Autowired
    private EmpleadoFupService service;

    @GetMapping("/obtenerDetallesDePersonaPorRfc/{rfc}")
    @Operation(summary = "Operaci\u00f3n para obtener datos de la persona para el FUP")
    public ResponseEntity<List<EmpleadoFupDTO>> listarEmpleadosFupPorRFC(@PathVariable String rfc) {
        List<EmpleadoFupDTO> datosEmpleado = service.listarEmpleadosFupPorRFC(rfc);
        if (datosEmpleado.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(datosEmpleado);
    }

    @GetMapping("/obtenerClaveFederalPorPuesto/{puesto}")
    @Operation(summary = "Operaci\u00f3n para obtener clave federal por categoria")
    public List<ClaveFederalProjection> obtenerClaveFederalPorCate(
            @PathVariable final String puesto) throws Exception {
        return service.obtenerClaveFederalPorCate(puesto);
    }

    @GetMapping("/obtenerPlazaPorClaveFederal/{claeveFederal}")
    @Operation(summary = "Operaci\u00f3n para obtener clave federal por categoria")
    public List<ClaveFederalProjection> obtenerPlazaPorClaveFederal(
            @PathVariable final String claeveFederal) throws Exception {
        return service.obtenerPlazaPorClaveFederal(claeveFederal);
    }
}
