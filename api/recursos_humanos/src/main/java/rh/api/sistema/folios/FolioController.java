package rh.api.sistema.folios;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;

import jakarta.persistence.EntityNotFoundException;
import rh.api.sistema.folios.FolioService.ResultadoBorrado;
import rh.core.persistence.model.FolioEntity;
import rh.core.persistence.model.TipoFolioEntity;
import rh.core.persistence.repository.TipoFolioRepository;

@RestController
@RequestMapping("/api/folio")
@CrossOrigin(origins = "*") // Permite peticiones desde cualquier origen (útil para pruebas)
public class FolioController {

    @Autowired
    private FolioService folioService;

    @Autowired
    private TipoFolioRepository tipoFolioRepository;

    public FolioController(FolioService folioService) {
        this.folioService = folioService;
    }




    // POST /api/folio  -> crea un nuevo TipoFolioEntity
    @PostMapping
    public ResponseEntity<TipoFolioEntity> crear(@RequestBody TipoFolioEntity body) {
        TipoFolioEntity creado = folioService.crear(body);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }


    /**
     * DELETE /api/folio/ultimos?tipoId=1&rango=20&dryRun=false
     * - tipoId  : ID del tipo de folio (requerido)
     * - rango   : 10, 20, 30, 40 o 50 (requerido)
     * - dryRun  : true = solo previsualiza; false = borra (por defecto false)
     */
    @DeleteMapping("/ultimos")
    public ResponseEntity<ResultadoBorrado> borrarUltimos(
            @RequestParam Long tipoId,
            @RequestParam Integer rango,
            @RequestParam(defaultValue = "false") boolean dryRun) {

        ResultadoBorrado res = folioService.borrarUltimosPorRango(tipoId, rango, dryRun);
        return ResponseEntity.ok(res);
    }



        /**
     * Devuelve todos los tipos de folio existentes sin repetir.
     * Endpoint: GET /api/tipos-folio
     */
    @GetMapping("/ListarTFolio")
    public ResponseEntity<List<TipoFolioEntity>> obtenerTiposFolioUnicos() {
        List<TipoFolioEntity> tipos =  folioService.listarTiposFolioUnicos();
        return ResponseEntity.ok(tipos);
    }


    // GET /recursos_humanos/api/folio/next?tipoId=1
    @GetMapping("/next")
    public Map<String, Object> getNextFolio(@RequestParam Long tipoId) throws Exception{
        return folioService.calcularSiguienteFolio(tipoId);
    }

    

    @GetMapping
    public Page<FolioEntity> getFolios(
            @RequestParam(value = "tipo", required = false) Long tipo,
            @RequestParam(value = "tipoId", required = false) Long tipoId,
            Pageable pageable) {
        Long filtro = (tipoId != null) ? tipoId : tipo;
        return folioService.listarFolios(filtro, pageable);
    }

    // Endpoint para generar un folio según el tipo recibido por query param
    @PostMapping("/generar")
    public ResponseEntity<String> generarFolio(@RequestParam("tipo") String tipo) {
        try {
            String folioGenerado = folioService.generarFolio(tipo); // Llama al servicio
            return ResponseEntity.ok(folioGenerado); // Devuelve el folio generado como respuesta 200 OK
        } catch (Exception e) {
            // Si algo falla, devuelve error 400 con el mensaje
            return ResponseEntity.badRequest().body("Error al generar folio: " + e.getMessage());
        }
    }

    // Endpoint para generar un folio para el documento de justificantes
    @PostMapping("/generarJustificante")
    public ResponseEntity<String> generarFolioJustificante(@RequestParam("tipo") String tipo,
            @RequestParam("subTipo") String subTipo, @RequestParam("rfc") String rfc) {
        try {
            String folioGenerado = folioService.generarFolioJustificante(tipo, subTipo, rfc);
            return ResponseEntity.ok(folioGenerado); // Devuelve el folio generado como respuesta 200 OK
        } catch (Exception e) {
            // Si algo falla, devuelve error 400 con el mensaje
            return ResponseEntity.badRequest().body("Error al generar folio justificante: " + e.getMessage());
        }
    }
}