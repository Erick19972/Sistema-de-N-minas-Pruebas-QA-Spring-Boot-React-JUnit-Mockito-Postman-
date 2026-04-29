package rh.api.sistema.configuracion.catalogos.parametros_sistema;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import rh.core.persistence.model.ParametrosSistemaEntity;

@CrossOrigin(origins = "${cors.allowed-origins}")
@RestController
@RequestMapping("/catalogos/parametros-sistema")
@Tag(name = "Parámetros de Sistema")
@Slf4j
public class ParametrosSistemaController {

    @Autowired
    private ParametrosSistemaService parametrosSistemaService;

    /**
     * Obtener un parametro sistema por su id
     * @param id
     * @return
     * @throws Exception
     */
    @GetMapping("/{id}")
    @Operation(summary = "Obtener un parámetro de sistema por ID")
    public ResponseEntity<ParametrosSistemaEntity> obtenerParametroSistemaPorId(@PathVariable Integer id) throws Exception {
        ParametrosSistemaEntity entidad = parametrosSistemaService.obtenerParametroSistemaPorId(id);
        return ResponseEntity.ok(entidad);
    }

    /**
     * Funcion para obtener la lista completa de parametros.
     * @return
     * @throws Exception
     */
    @GetMapping()
    @Operation(summary = "Obtener lista de todos los parámetros de sistema")
    public ResponseEntity<List<ParametrosSistemaEntity>> obtenerParametrosSistema() throws Exception {
        List<ParametrosSistemaEntity> lista = parametrosSistemaService.obtenerParametrosSistema();
        return ResponseEntity.ok(lista);
    }

    /**
     * Funcion para guardar parametros sistema.
     * @param request
     * @return
     * @throws Exception
     */
    @PostMapping()
    @Operation(summary = "Crear un nuevo parámetro de sistema")
    public ResponseEntity<String> guardarParametroSistema(@RequestBody ParametrosSistemaEntity request) throws Exception {
        parametrosSistemaService.guardarParametroSistema(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("Parámetros guardados exitosamente");
    }

    /**
     * Funcion para actualizar parametros sistema.
     * @param request
     * @return
     * @throws Exception
     */
    @PutMapping()
    @Operation(summary = "Actualizar un parámetro de sistema existente")
    public ResponseEntity<String> actualizarParametroSistema(@RequestBody ParametrosSistemaEntity request) throws Exception {
        parametrosSistemaService.actualizarParametroSistema(request);
        return ResponseEntity
                .ok("Parámetros actualizados exitosamente");
    }

    /**
     * Funcion para eliminar un parametro por id
     * @param id
     * @return
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un parámetro de sistema por ID")
    public ResponseEntity<String> eliminarParametroSistemaPorId(@PathVariable Integer id) {
        boolean ok = parametrosSistemaService.eliminarParametroSistemaPorId(id);
        if (ok) {
            return ResponseEntity.ok("Parámetros eliminados exitosamente");
        } else {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body("No se encontró parámetro con ID " + id);
        }
    }
}