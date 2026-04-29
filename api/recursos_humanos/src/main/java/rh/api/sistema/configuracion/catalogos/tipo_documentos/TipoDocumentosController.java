package rh.api.sistema.configuracion.catalogos.tipo_documentos;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rh.core.persistence.model.TipoDocumentoEntity;

import java.util.List;

@CrossOrigin(origins = "${cors.allowed-origins}")
@RestController
@RequestMapping("/tipo_documentos")
public class TipoDocumentosController {

    @Autowired
    private TipoDocumentosService service;

    /**
     * Funcion que regresa una lista de tipo de documentos.
     * Validaciones:
     * Si recibe como parametro el tipo de carga Id regresa filtrado por el id recibido y tambien los filtra por los que estan habilitados.
     * Si recibe como parametro el tipo de tramite Id regresa filtrado por el id recibido y tambien los filtra por los que estan habilitados.
     * Si recibe ambos parametros tipoCargaId y tipoTramiteId regresa una lista filtrada por ambos parametros y tambien los filtra por los que estan habilitados.
     * Si no recibe ningun porametro entonces regresa la lista completa de tipo de documentos.
     * @param tipoCargaId
     * @param tipoTramiteId
     * @return Lista de tipo de documentos.
     */
    @GetMapping()
    @Operation(summary = "Lista tipos de documentos por filtros opcionales tipoCargaId y tipoTramiteId")
    public List<TipoDocumentoEntity> listarTiposDocumentos(
            @RequestParam(required = false) @Parameter(description = "ID del tipo de carga") Integer tipoCargaId,
            @RequestParam(required = false) @Parameter(description = "ID del tipo de trámite") Integer tipoTramiteId) {
        return service.obtenerTipoDocumentos(tipoCargaId, tipoTramiteId);
    }

    @GetMapping("/firma-electronica")
    @Operation(summary = "Lista tipos de documentos que necesitan Firma Electrónica")
    public List<TipoDocumentoEntity> listarTiposDocumentosFirmaElectronica() {
        return service.obtenerTipoDocumentosFirmaElectronica();
    }

    @PostMapping
    @Operation(summary = "Crear nuevo tipo de documento")
    public ResponseEntity<?> crearTipoDocumento(
            @RequestBody TipoDocumentoEntity tipoDocumento) {
        return service.crearTipoDocumento(tipoDocumento);
    }

    @PostMapping("/list")
    @Operation(summary = "Crear nuevo tipo de documento")
    public ResponseEntity<?> crearTipoDocumento(
            @RequestBody List<TipoDocumentoEntity> lstTiposDocumento) {
        return service.crearTipoDocumento(lstTiposDocumento);
    }

    @PutMapping("/{tipoDocumentoId}")
    @Operation(summary = "Actualizar tipo de documento existente")
    public ResponseEntity<?> actualizarTipoDocumento(
            @PathVariable("tipoDocumentoId")
            @Parameter(description = "ID del tipo de documento") Integer tipoDocumentoId,
            @RequestBody TipoDocumentoEntity tipoDocumento) {
        return service.actualizarTipoDocumento(tipoDocumentoId, tipoDocumento);
    }

    @GetMapping("/{tipoDocumentoId}")
    @Operation(summary = "Obtener un tipo de documento por ID")
    public ResponseEntity<?> obtenerTipoDocumento(
            @PathVariable("tipoDocumentoId")
            @Parameter(description = "ID del tipo de documento") Integer tipoDocumentoId) {
        return service.obtenerTipoDocumento(tipoDocumentoId);
    }

    @DeleteMapping("/{tipoDocumentoId}")
    @Operation(summary = "Obtener un tipo de documento por ID")
    public ResponseEntity<?> eliminarTipoDocumento(
            @PathVariable("tipoDocumentoId")
            @Parameter(description = "ID del tipo de documento") Integer tipoDocumentoId) {
         service.eliminarTipoDocumento(tipoDocumentoId);
         return ResponseEntity.ok().build();
    }

}
