package rh.api.sistema.configuracion.fup;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import rh.api.sistema.configuracion.fup.interfaces.FupCortosProjection;
import rh.api.sistema.configuracion.fup.interfaces.FupData;
import rh.core.persistence.model.FupEntity;

import org.springframework.core.io.Resource;
import java.util.List;

@CrossOrigin(origins = "${cors.allowed-origins}")
@RestController
@RequestMapping("/api/formatos/fup")
@Tag(name = "FUP")
public class FupController {

    @Autowired
    private FupService fupService;

    @PostMapping("/guardar-fup")
    @Operation(summary = "Operación para guardar el FUP y generar el documento PDF")
    public ResponseEntity<?> guardarFup(@RequestBody FupData request) throws Exception {
        return fupService.guardarFup(request);
    }

    @GetMapping("/obtener-lista/fups-cortos")
    @Operation(summary = "Operaci\u00f3n para obtener la lista de Fups cortos")
    public  List<FupCortosProjection> obtenesListaFupsCortos () throws Exception{
        return fupService.obtenesListaFupsCortos();
    }

    @GetMapping("/obtener/lista-fups")
    @Operation(summary = "Operaci\u00f3n para obtener la lista de Fups")
    public List<FupData> obtenerListaFups()throws Exception{
        return fupService.obtenerListaFups();
    }

    @GetMapping("/rfc/{rfc}/tramite-id/{tramiteId}")
    @Operation(summary = "Operaci\u00f3n para obtener un fup por su id")
    public ResponseEntity<?> obtenerFup(@PathVariable String rfc,@PathVariable Integer tramiteId){
        return fupService.obtenerFup(rfc, tramiteId);
    }

    @PutMapping("")
    @Operation(summary = "Operaci\u00f3n para actualizar los datos de un fup")
    public ResponseEntity<?> actualizarFup(@RequestBody FupData request){
        return fupService.actualizarFup(request);
    }

    @PostMapping("/actualizar/estatus-fup")
    @Operation(summary = "Operaci\u00f3n para actualizar el estatus de un fup")
    public ResponseEntity<?> actualizarEstatusFup(@RequestBody RequestFupEstatus request) throws Exception{
        return fupService.actualizarEstatusFup(request);
    }

    /**
     * Endpoint para obtener una lista de opciones para un desplegable.
     * Permite solicitudes CORS desde "https://localhost:3000".
     * @return Lista de objetos.
     */
    @GetMapping("/obtener/lista")
    @Operation(summary = "Obtener opciones para la lista desplegable")
    @Tag(name = "FUP")
    public List<OptionDto> obtenerOpciones() {
        return fupService.obtenerOpciones();
    }

    /**
     * Endpoint para cargar y validar un archivo recibido.
     * Verifica que cumpla con los criterios definidos para tipo y tamaño.
     * Permite solicitudes CORS desde "https://localhost:3000".
     *
     * @param file Archivo recibido desde el cliente.
     * @return indicando el resultado de la validación.
     */
    @PostMapping("/cargar/documento")
    @Operation(summary = "Simular carga de documentos")
    @Tag(name = "FUP")
    public ResponseEntity<?> cargarDocumento(@RequestParam("file") MultipartFile file) {
        return fupService.validarArchivo(file);
    }

    @GetMapping("/{rfc}")
    @Operation(summary = "Obtiene todos los datos de la plantilla filtrados por RFC")
    public ResponseEntity<List<FupData>> getDatosPlantillaByRFC(@PathVariable String rfc) {
        try {
            List<FupData> datosPlantilla = fupService.getDatosPlantillaByRFC(rfc);
            return ResponseEntity.ok(datosPlantilla);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(null);
        }
    }

    @DeleteMapping("/datos-fup")
    public ResponseEntity<?> eliminaDatosFup(@RequestBody PayloadDeleteFup deleteData){

        fupService.deleteDataFup(deleteData);

        return ResponseEntity.ok( "Elemento Eliminado Correctamente" );

    }
}
