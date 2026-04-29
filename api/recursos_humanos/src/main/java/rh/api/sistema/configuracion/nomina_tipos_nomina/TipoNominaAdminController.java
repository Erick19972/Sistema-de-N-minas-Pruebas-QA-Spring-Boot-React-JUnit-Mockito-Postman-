package rh.api.sistema.configuracion.nomina_tipos_nomina;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import rh.core.persistence.model.TipoNominaConceptoEntity;
import rh.core.persistence.model.TipoNominaEntity;

@CrossOrigin(origins = "${cors.allowed-origins}")
@RestController
@RequestMapping("/api/nomina/tipos-nomina")
public class TipoNominaAdminController {

    @Autowired
    private TipoNominaAdminService tipoNominaService;

    // Endpoint para crear tipo de nómina
    @PostMapping
    public ResponseEntity<TipoNominaEntity> crearTipoNomina(@RequestBody TipoNominaEntity tipoNomina) {
        TipoNominaEntity nuevo = tipoNominaService.guardarTipoNomina(tipoNomina);
        return ResponseEntity.ok(nuevo);
    }

    // Endpoint para asociar percepciones a tipo de nómina
    @PostMapping("/conceptos")
    public ResponseEntity<List<TipoNominaConceptoEntity>> guardarConceptos(@RequestBody TipoNominaConceptosDTO dto) {
        List<TipoNominaConceptoEntity> conceptos = tipoNominaService.guardarConceptosPorTipoNomina(dto);
        return ResponseEntity.ok(conceptos);
    }

    // Endpoint para obtener todos los tipos de nómina
    @GetMapping
    public ResponseEntity<List<TipoNominaEntity>> obtenerTodosLosTiposNomina() {
        List<TipoNominaEntity> tipos = tipoNominaService.obtenerTodosLosTiposNomina();
        return ResponseEntity.ok(tipos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<List<TipoNominaConceptoEntity>> obtenerTipoNominaPorId(@PathVariable Long id) {
        List<TipoNominaConceptoEntity> dto = tipoNominaService.obtenerDetallePorId(id);
        return ResponseEntity.ok(dto);
    }

    @PutMapping("/actualizar-conceptos")
    public ResponseEntity<TipoNominaEntity> actualizarTipoNominaYPercepciones(@RequestBody TipoNominaConceptosDTO dto) {
        TipoNominaEntity actualizado = tipoNominaService.actualizarTipoNominaYPercepciones(dto);
        return ResponseEntity.ok(actualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarTipoNomina(@PathVariable("id") Integer id) {
        try {
            tipoNominaService.eliminarTipoNominaConPercepciones(id);
            return ResponseEntity.noContent().build(); // 204 No Content
        } catch (RuntimeException ex) {
            return ResponseEntity.notFound().build(); // 404 Not Found
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); // 500 Internal Server Error
        }
    }

}
// No regreses leyendas solo el 201

// Falta hacer un get /id (Es el tipo_nomina_id) que te traiga un objeto DTO
// DEBE TENER UN OBJETO TipoNominaEntity
// y DEBE Tener una lista de tipo TipoNominaConceptos a modo de que esten
// relacionados por el tipo_nomina_id.

// Otro que sea GET y te traiga TODO TipoNominaEntity

// Hacer un PUT que actualice un objeto TipoNomina y la lista de
// enteros(Percepsiones)
// Lo que debe hacer ir y buscar un Tipo de Nomina By ID y actualizar todos los
// valores que le lleguen
// Eliminar todos elemento de la tabla TipoNominaConcepto where TipoNomina ID o
// By TipoNomina ID
// Y luego de eliminar debe insertar una nueva lista de numeros enteros
// (Percepsiones)
// Todo en el mismo metodo PUT

// Para el Delete primero eliminamos las percepciones (Arreglo de enteros) y
// despues eliminamos el tipo de nomina Entity
// Todo mediante un ID