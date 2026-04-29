package rh.api.sistema.configuracion.centros_trabajo;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.multipart.MultipartFile;
import rh.api.sistema.configuracion.centros_trabajo.dtos.CargaJobStartResponse;
import rh.api.sistema.configuracion.centros_trabajo.dtos.CargaJobStatusResponse;
import rh.api.sistema.configuracion.centros_trabajo.dtos.ResultadoCargaCentrosDTO;
import rh.core.persistence.model.CentrosTrabajoCargaJobEntity;
import rh.core.persistence.model.MotorNominaCentroTrabajoEntity;
import rh.core.persistence.model.TipoCentroTrabajoEntity;
import rh.core.persistence.repository.CentrosTrabajoCargaJobRepository;

@CrossOrigin(origins = "${cors.allowed-origins}") 
@RestController
@RequestMapping("/centros-trabajo")
@Tag(name = "Centro Trabajo")
@Slf4j
public class CentroTrabajoController {

    @Autowired
    private CentroTrabajoService centroTrabajoService;

    private final CentrosTrabajoCargaJobRepository jobRepo;

    @Autowired
    public CentroTrabajoController(CentrosTrabajoCargaJobRepository jobRepo) {
        this.jobRepo = jobRepo;
    }

    @GetMapping("/obtenerTipoCentroTrabajoPorId/{id}")
    @Operation(summary = "Operaci\u00f3n para obtener un tipo centro de trabajo por ID")
    public TipoCentroTrabajoEntity obtenerTipoCentroTrabajoPorId(@PathVariable final Integer id) throws Exception {
        return centroTrabajoService.obtenerTipoCentroTrabajoPorId(id);
    }

    @GetMapping("/obtenerTipoCentrosTrabajo")
    @Operation(summary = "Operaci\u00f3n para obtener una lista de tipo de CT")
    public List<TipoCentroTrabajoEntity> obtenerTipoCentrosTrabajo() throws Exception {
        return centroTrabajoService.obtenerTipoCentrosTrabajo();
    }
    @PostMapping("/guardarTipoCentroTrabajo")
    @Operation(summary = "Operaci\u00f3n para guardar o modificar un tipo centro de trabajo")
    public TipoCentroTrabajoEntity guardarTipoCentroTrabajo(@RequestBody TipoCentroTrabajoEntity request) throws Exception {
        return centroTrabajoService.guardarTipoCentroTrabajo(request);
    }

    @PostMapping("/eliminarTipoCentroTrabajoPorId/{id}")
    @Operation(summary = "Operaci\u00f3n para eliminar un tipo centro de trabajo por ID")
    public boolean eliminarTipoCentroTrabajoPorId(@PathVariable final Integer id) {
        return centroTrabajoService.eliminarTipoCentroTrabajoPorId(id);
    }

    @GetMapping("")
    @Operation(summary = "Operaci\u00f3n para obtener un tipo centro de trabajo por ID")
    public ResponseEntity<?> obtenerListaCentrosTrabajo() throws Exception {


        return ResponseEntity.ok( centroTrabajoService.obtenerListaCentroTrabajo());
    }

    @GetMapping("/cctcve/{claveCct}")
    @Operation(summary = "Operaci\u00f3n para obtener un tipo centro de trabajo por ID")
    public ResponseEntity<?> obtenerListaCentrosTrabajoCveCct(@PathVariable("claveCct") String cveCct) throws Exception {
        return ResponseEntity.ok( centroTrabajoService.obtenerListaCentroTrabajoByClaveCct(cveCct));
    }

    @PostMapping(value = "/carga-masiva-async", consumes = {"multipart/form-data"})
    @Operation(summary = "Inicia carga masiva de Centros de Trabajo (asíncrona)")
    public ResponseEntity<CargaJobStartResponse> start(
            @RequestPart("file") MultipartFile file,
            @RequestParam(name = "actualizarSiExiste", defaultValue = "true") boolean actualizarSiExiste,
            @RequestParam(name = "tipoCctDefault", required = false) Integer tipoCctDefault
    ) throws Exception {
        String jobId = centroTrabajoService.startCarga(file, actualizarSiExiste, tipoCctDefault);
        return ResponseEntity.ok(
                CargaJobStartResponse.builder()
                        .jobId(jobId)
                        .mensaje("Carga en proceso. Usa GET /centros-trabajo/carga-masiva-async/{jobId} para ver el estatus.")
                        .build()
        );
    }

    @GetMapping("/carga-masiva-async/{jobId}")
    @Operation(summary = "Consulta el estatus de una carga masiva")
    public ResponseEntity<CargaJobStatusResponse> status(@PathVariable String jobId) {
        CentrosTrabajoCargaJobEntity j = jobRepo.findById(jobId).orElse(null);
        if (j == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(
                CargaJobStatusResponse.builder()
                        .jobId(j.getId())
                        .estado(j.getEstado())
                        .mensaje(j.getMensaje())
                        .totalLeidas(j.getTotalLeidas())
                        .insertados(j.getInsertados())
                        .actualizados(j.getActualizados())
                        .duplicados(j.getDuplicados())
                        .conError(j.getConError())
                        .build()
        );
    }
}
