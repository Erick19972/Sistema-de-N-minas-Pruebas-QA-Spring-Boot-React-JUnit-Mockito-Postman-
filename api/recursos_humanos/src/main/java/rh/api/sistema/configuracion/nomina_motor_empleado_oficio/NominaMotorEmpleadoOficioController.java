package rh.api.sistema.configuracion.nomina_motor_empleado_oficio;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import rh.api.sistema.configuracion.nomina_motor_empleado_oficio.dto.CargaMasivaResponse;
import rh.api.sistema.configuracion.nomina_motor_empleado_oficio.dto.NominaMotorEmpleadoOficioDTO;
import rh.api.sistema.configuracion.nomina_motor_empleado_oficio.dto.NominaMotorEmpleadoOficioPensionAlimenticiaDTO;
import rh.core.persistence.model.EmpleadoOficioPercepcionDTO;
import rh.core.persistence.model.NominaMotorEmpleadoOficio;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;

import io.swagger.v3.oas.annotations.Operation;

import java.sql.SQLException;
import java.util.List;

@CrossOrigin(origins = "${cors.allowed-origins}")
@RestController
@RequestMapping("/api/nomina-motor/empleado-oficio")
@Tag(name = "Nomina Motor Conceptos Empleado Por Oficio ")
@Slf4j
public class NominaMotorEmpleadoOficioController {

    @Autowired
    NominaMotorEmpleadoOficioService empleadoOficioService;

    @PostMapping
    public ResponseEntity<?> createEmpleadoOficio(
            @RequestBody NominaMotorEmpleadoOficioPensionAlimenticiaDTO request) {

        return ResponseEntity.ok(empleadoOficioService.createNominaMotorEmpleadoOficio(request));

    }

    @PostMapping("/carga-masiva")
    public ResponseEntity<CargaMasivaResponse> cargaMasiva(@RequestBody List<NominaMotorEmpleadoOficioDTO> lista) {
        try {
            CargaMasivaResponse response = empleadoOficioService.cargaMasiva(lista);
            return ResponseEntity.ok(response);
        } catch (SQLException e) {
            CargaMasivaResponse errorResponse = new CargaMasivaResponse();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getEmpleadoOficioById(@PathVariable Long id) {

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(empleadoOficioService.getDTOEmpleadoOficioById(id));
                //.body(empleadoOficioService.getNominaMotorEmpleadoOficioById(id));

    }

    @GetMapping("/empleados")
    @Operation(summary = "Obtener lista paginada de NominaMotorEmpleadoOficio")
    public ResponseEntity<Page<EmpleadoOficioPercepcionDTO>> getAllNominaMotorEmpleadoOficio(
            @RequestParam(required = false) String rfc,
            @RequestParam(required = false) String nombreCompleto,
            @RequestParam(required = false) Integer desde,
            @RequestParam(required = false) Integer hasta,
            @RequestParam(required = false) String cveEstatal,
            @RequestParam(required = false, name = "descripcion") String descripcion,
            @RequestParam(required = false) String numeroEmpleado,
            @PageableDefault(size = 10, page = 0, sort = "id") Pageable pageable) {

        Page<EmpleadoOficioPercepcionDTO> result = empleadoOficioService.getAllNominaMotorEmpleadoOficio(
                rfc,
                nombreCompleto,
                desde,
                hasta,
                cveEstatal,
                descripcion,
                numeroEmpleado,
                pageable);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/empleados/{empleadoId}")
    public ResponseEntity<List<NominaMotorEmpleadoOficioDTO>> getAllEmpleadoOficioByEmpleadoId(
            @PathVariable Integer empleadoId) {

        return ResponseEntity.ok(empleadoOficioService.getNominaMotorEmpleadoOficioByEmpleadoId(empleadoId));

    }

    @PutMapping("/{id}")
    public ResponseEntity<NominaMotorEmpleadoOficio> updateEmpleadoOficioById(
            @PathVariable Long id,
            @RequestBody NominaMotorEmpleadoOficioPensionAlimenticiaDTO request) { 
        return ResponseEntity.ok(empleadoOficioService.updateNominaMotorEmpleadoOficioById(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity deleteEmpleadoOficioById(@PathVariable Long id) {

        empleadoOficioService.deleteNominaMotorEmpleadoOficioById(id);
        return ResponseEntity.ok().build();

    }

}