package rh.api.sistema.configuracion.empleado;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import rh.api.sistema.configuracion.empleado.dto.CrearEmpleadoInterinoRequest;
import rh.api.sistema.configuracion.empleado.dto.EmpleadoPlazaBusquedaDTO;
import rh.api.sistema.configuracion.empleado.interfaces.EmpleadoCapitalHumanoPlazaHistoricoResponse;
import rh.api.sistema.configuracion.empleado.interfaces.EmpleadoCapitalHumanoPlazaResponse;
import rh.api.sistema.configuracion.empleado.interfaces.EmpleadoPlazaConceptosResponse;
import rh.api.sistema.configuracion.empleado.interfaces.EmpleadoPlazaHistoricoResponse;
import rh.api.sistema.configuracion.empleado.interfaces.EmpleadoPlazaResponse;
import rh.core.persistence.model.EmpleadoEntity;

@CrossOrigin(origins = "${cors.allowed-origins}")
@RestController
@RequestMapping("/empleados")
public class EmpleadoController {

    @Autowired
    private EmpleadoService empleadoService;

    @PostMapping("/agregarNuevoEmpleado")
    @Operation(summary = "Operaci\u00f3n para guardar un Empleado")
    public EmpleadoEntity agregarNuevoEmpleado(@RequestBody final EmpleadoEntity request) throws Exception {
        return empleadoService.agregarNuevoEmpleado(request);
    }

    @GetMapping("/obtenerEmpleadoPorId/{id}")
    @Operation(summary = "Operaci\u00f3n para obtener Empleado por ID")
    public ResponseEntity<?> obtenerEmpleadoPorId(
            @PathVariable final Integer id) throws Exception {
        return empleadoService.obtenerEmpleadoPorId(id);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Operaci\u00f3n para obtener Empleado por ID")
    public ResponseEntity<?> getEmpleadoById(
            @PathVariable final Integer id) throws Exception {
        return empleadoService.obtenerEmpleadoPorId(id);
    }

    @GetMapping("/centros-trabajo")
    public ResponseEntity<?> getEmpleadosCentrosTrabajo(){
        return empleadoService.obtenerEmpleadosCentroTrabajo(null);
    }

    @GetMapping("/centros-trabajo/{cveCT}")
    public ResponseEntity<?> getEmpleadosCentrosTrabajo(@PathVariable("cveCT") String centroTrabajo){
        return empleadoService.obtenerEmpleadosCentroTrabajo(centroTrabajo);
    }

    @GetMapping("/{idEmpleado}/plazas")
    public ResponseEntity<?> getPlazaByEmpleadoId(@PathVariable("idEmpleado") final Integer idEmpleado) {
        EmpleadoPlazaResponse empleado = empleadoService.getPlazasEmpleado(idEmpleado);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(empleado);
    }

    @GetMapping("/{idEmpleado}/capital-humano/plazas")
    public ResponseEntity<?> getCapitalHumanoPlazaByEmpleadoId(@PathVariable("idEmpleado") final Integer idEmpleado) {
        EmpleadoCapitalHumanoPlazaResponse empleado = empleadoService.getCapitalHumanoPlazasEmpleado(idEmpleado);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(empleado);
    }

    @GetMapping("/{idEmpleado}/plazas/historicos")
    public ResponseEntity<EmpleadoPlazaHistoricoResponse> getHistoricoPlazaByEmpleadoId(
            @PathVariable("idEmpleado") final Integer idEmpleado) {
        EmpleadoPlazaHistoricoResponse empleado = empleadoService.getPlazasEmpleadoHistorico(idEmpleado);
        return ResponseEntity.ok().body(empleado);
    }

    @GetMapping("/{idEmpleado}/capital-humano/plazas/historicos")
    public ResponseEntity<?> getHistoricoCapitalHumanoPlazaByEmpleadoId(
            @PathVariable("idEmpleado") final Integer idEmpleado) {
        EmpleadoCapitalHumanoPlazaHistoricoResponse empleado = empleadoService
                .getCapitalHumanoPlazasEmpleadoHistorico(idEmpleado);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(empleado);
    }

    @GetMapping("/{idEmpleado}/plazas/conceptos")
    public ResponseEntity<EmpleadoPlazaConceptosResponse> getConceptosPlazaByEmpleadoId(
            @PathVariable("idEmpleado") final Integer idEmpleado) {
        EmpleadoPlazaConceptosResponse empleado = empleadoService.getConceptosPlazasEmpleado(idEmpleado);
        return ResponseEntity.ok().body(empleado);
    }

    @GetMapping
    @Operation(summary = "Obtener lista paginada de empleados con filtros opcionales")
    public Page<EmpleadoEntity> obtenerEmpleados(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) String rfc,
            @RequestParam(required = false) String numEmpleado,
            @RequestParam(required = false) String tipoEmpleado) throws Exception {
        Pageable pageable = null;
        if (page != null && size != null) {
            pageable = PageRequest.of(page, size);
        }
        return empleadoService.obtenerEmpleados(pageable, nombre, rfc, numEmpleado, tipoEmpleado);
    }


    /**
     * Actualiza los datos personales de un empleado.
     * * @param idEmpleado ID del empleado a actualizar.
     * @param empleado   Datos personales nuevos.
     * @return ResponseEntity con la respuesta.
     */
    @PutMapping("/actualizarDatosPersonales/{idEmpleado}")
    @Operation(summary = "Operaci\u00f3n para actualizar datos personales del empleado")
    public ResponseEntity<?> actualizarDatosPersonales(
            @PathVariable Integer idEmpleado,
            @RequestBody EmpleadoEntity empleado) {
        return empleadoService.actualizarDatosPersonales(idEmpleado, empleado);
    }

    /**
     * Actualiza la información del currículum de un empleado.
     * * @param idEmpleado ID del empleado a actualizar.
     * @param empleado   Datos del currículum nuevos.
     * @return ResponseEntity con la respuesta.
     */

    @PutMapping("/actualizaCurriculum/{idEmpleado}")
    @Operation(summary = "Operaci\u00f3n para actualizar curriculum del empleado")
    public ResponseEntity<?> actualizarCurriculum(
            @PathVariable Integer idEmpleado,
            @RequestBody EmpleadoEntity empleado) {
        return empleadoService.actualizarCurriculum(idEmpleado, empleado);
    }

    @GetMapping("/buscar")
    @Operation(summary = "Buscar empleados por RFC, nombre o número de empleado")
    public ResponseEntity<List<EmpleadoPlazaBusquedaDTO>> buscarEmpleados(
            @RequestParam("criterio") String criterio) {

        List<EmpleadoPlazaBusquedaDTO> resultado = empleadoService.buscarEmpleados(criterio);

        if (resultado.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(resultado);
    }

    @PostMapping("/interinos")
    @Operation(summary = "Crear empleado interino (tipo_empleado='II' por defecto)")
    public ResponseEntity<?> crear(@RequestBody CrearEmpleadoInterinoRequest request) {
        return empleadoService.crearInterino(request);
    }

    @PutMapping("/actualizar/{idEmpleado}")
    @Operation(summary = "Actualizar (parcial) un empleado por ID")
    public ResponseEntity<?> actualizarEmpleado(
            @PathVariable Integer idEmpleado,
            @RequestBody EmpleadoEntity empleadoRequest) {
        return empleadoService.actualizarEmpleado(idEmpleado, empleadoRequest);
    }

}