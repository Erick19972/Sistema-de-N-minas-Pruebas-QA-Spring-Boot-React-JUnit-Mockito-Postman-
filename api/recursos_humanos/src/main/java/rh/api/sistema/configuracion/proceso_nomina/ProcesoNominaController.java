package rh.api.sistema.configuracion.proceso_nomina;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rh.api.sistema.configuracion.proceso_nomina.Dtos.EmpleadoFiltroDto;

import java.util.List;

@RestController
@RequestMapping("/proceso-nomina/filtros/empleados")
@CrossOrigin(origins = "${cors.allowed-origins}")
@Tag(name = "ProcesoNomina")
@Slf4j
public class ProcesoNominaController {

    private final ProcesoNominaService servicio;

    public ProcesoNominaController(ProcesoNominaService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @Operation(summary = "Obtener empleados con todos los filtros")
    public ResponseEntity<List<EmpleadoFiltroDto>> getEmpleadosConFiltros(
            @RequestParam(name = "idRegistroEmpleado",required = false) Integer idRegistroEmpleado,
            @RequestParam(name = "numeroEmpleado",    required = false) String numeroEmpleado,
            @RequestParam(name = "rfc",               required = false) String rfc,
            @RequestParam(name = "nombre",            required = false) String nombre,
            @RequestParam(name = "primerApellido",    required = false) String primerApellido,
            @RequestParam(name = "segundoApellido",   required = false) String segundoApellido,
            @RequestParam(name = "curp",              required = false) String curp,
            @RequestParam(name = "claveCct",          required = false) String claveCct,
            @RequestParam(name = "centroTrabajo",     required = false) String centroTrabajo,
            @RequestParam(name = "plazaPresupuestal", required = false) String plazaPresupuestal,
            @RequestParam(name = "claveFederal",      required = false) String claveFederal,
            @RequestParam(name = "puesto",            required = false) String puesto,
            @RequestParam(name = "categoria",         required = false) String categoria,
            @RequestParam(name = "modeloId",          required = false) Integer modeloId,
            @RequestParam(name = "modeloNombre",      required = false) String modeloNombre,
            @RequestParam(name = "codigoPago",        required = false) String codigoPago,
            @RequestParam(name = "unidad",            required = false) String unidad,
            @RequestParam(name = "subUnidad",         required = false) String subUnidad,
            @RequestParam(name = "horas",             required = false) Integer horas
    ) {
        List<EmpleadoFiltroDto> resultado = servicio.getEmpleadosConFiltros( idRegistroEmpleado,
                numeroEmpleado, rfc, nombre, primerApellido, segundoApellido,
                curp, claveCct, centroTrabajo, plazaPresupuestal, claveFederal,
                puesto, categoria, modeloId, modeloNombre,
                codigoPago, unidad, subUnidad, horas
        );
        return ResponseEntity.ok(resultado);
    }
}
