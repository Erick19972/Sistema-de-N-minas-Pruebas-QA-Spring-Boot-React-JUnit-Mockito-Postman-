package rh.api.sistema.configuracion.nomina_motor_tabuladores;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import rh.api.sistema.configuracion.nomina_motor_tabuladores.dto.*;
import rh.api.sistema.configuracion.nomina_motor_tipo_tabulador.TipoTabuladorRequestDos;
import rh.core.persistence.model.NominaMotorTabuladoresEntity;

import java.util.List;

@CrossOrigin(origins = "${cors.allowed-origins}")
@RestController
@RequestMapping("/api/nomina-motor/tabuladores")
@Tag(name = "Nomina Motor Tabuladores")
@Slf4j
public class NominaMotorTabuladoresController {

    @Autowired
    private NominaMotorTabuladoresService tabuladoresService;

    @GetMapping("/vista-tabla/{tabuladorNombreId}")
    @Operation(summary = "Obtiene los datos de un tabulador pivotados en formato de tabla para el frontend.")
    public ResponseEntity<TabuladorVistaDTO> getTabuladorParaVista(
            @PathVariable Integer tabuladorNombreId,
            @RequestParam(required = false) Long cveFedId,
            @RequestParam(required = false) Long puestoId,
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(required = false) Integer tipoTabulador) {
        log.info("Solicitando datos para la vista de tabla del tabulador ID: {}", tabuladorNombreId);
        TabuladorVistaDTO vista = tabuladoresService.getTabuladorParaVista(tabuladorNombreId, cveFedId, puestoId,
                categoriaId, tipoTabulador);
        return ResponseEntity.ok(vista);
    }

    @PostMapping(value = "/carga-masiva", consumes = "multipart/form-data")
    @Operation(summary = "Carga masiva de tabuladores desde archivos XLSX, asociando un tipo a cada archivo.")
    public ResponseEntity<CargaTabuladorResponse> cargaMasivaTabuladores(
            @RequestPart("tipoTabulador") TipoTabuladorRequestDos tipoTabulador,
            @RequestPart(value = "fileConPlan", required = false) MultipartFile fileConPlan,
            @RequestPart(value = "fileSinPlan", required = false) MultipartFile fileSinPlan,
            @RequestPart(value = "fileInterinos", required = false) MultipartFile fileInterinos) {

        log.info("Iniciando carga masiva para el tipo de tabulador: {}", tipoTabulador.getNombre());

        CargaTabuladorResponse response = tabuladoresService.procesarCargaMasiva(tipoTabulador, fileConPlan,
                fileSinPlan, fileInterinos);

        log.info("Carga masiva finalizada. Insertados: {}, Omitidos: {}", response.getTotalInsertados(),
                response.getTotalOmitidos());
        return ResponseEntity.ok(response);
    }

    @PutMapping(value = "/editar-carga-masiva", consumes = "multipart/form-data")
    @Operation(summary = "Edita una carga masiva existente, actualizando, insertando u omitiendo registros.")
    public ResponseEntity<CargaTabuladorResponse> editarCargaMasiva(
            @RequestPart("tipoTabulador") TipoTabuladorRequestDos tipoTabulador,
            @RequestPart(value = "fileConPlan", required = false) MultipartFile fileConPlan,
            @RequestPart(value = "fileSinPlan", required = false) MultipartFile fileSinPlan,
            @RequestPart(value = "fileInterinos", required = false) MultipartFile fileInterinos) {

        log.info("Iniciando edición de carga masiva para el tabulador ID: {}", tipoTabulador.getId());
        CargaTabuladorResponse response = tabuladoresService.procesarEdicionMasiva(tipoTabulador, fileConPlan,
                fileSinPlan, fileInterinos);
        log.info("Edición finalizada. Actualizados: {}, Insertados: {}, Omitidos: {}", response.getTotalActualizados(),
                response.getTotalInsertados(), response.getTotalOmitidos());
        return ResponseEntity.ok(response);
    }

    @PostMapping
    @Operation(summary = "Crea un nuevo tabulador de forma individual.")
    public ResponseEntity<NominaMotorTabuladoresEntity> createTabulador(
            @RequestBody TabuladorCreateDTO tabuladorCreateDTO) {
        log.info("Creando un nuevo tabulador individual");
        NominaMotorTabuladoresEntity nuevoTabulador = tabuladoresService.createTabulador(tabuladorCreateDTO);
        return new ResponseEntity<>(nuevoTabulador, HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "Obtiene una lista paginada de tabuladores con filtros opcionales.")
    public ResponseEntity<Page<NominaMotorTabuladoresEntity>> getTabuladores(
            @RequestParam Integer tabuladorNombreId,
            @RequestParam(required = false) Long cveFedId,
            @RequestParam(required = false) Long puestoId,
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(required = false) Integer tipoTabulador,
            Pageable pageable) {
        log.info("Buscando tabuladores para el nombre de tabulador ID: {}", tabuladorNombreId);
        Page<NominaMotorTabuladoresEntity> pagina = tabuladoresService.getTabuladores(tabuladorNombreId, cveFedId,
                puestoId, categoriaId, tipoTabulador, pageable);
        return ResponseEntity.ok(pagina);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtiene un tabulador por su ID.")
    public ResponseEntity<NominaMotorTabuladoresEntity> getTabuladorById(@PathVariable Long id) {
        log.info("Buscando tabulador con ID: {}", id);
        NominaMotorTabuladoresEntity tabulador = tabuladoresService.getTabuladorById(id);
        return ResponseEntity.ok(tabulador);
    }

    @GetMapping("/consulta-actual")
    @Operation(summary = "Consulta tabuladores por IDs, filtrando por el tabulador actual.")
    public ResponseEntity<List<NominaMotorTabuladoresEntity>> getTabuladorActualByParams(
            @RequestParam Long cveId,
            @RequestParam Long puestoId,
            @RequestParam Long categoriaId,
            @RequestParam Long percepcionId) {
        log.info("Buscando tabulador actual por parámetros: cveId={}, puestoId={}, categoriaId={}, percepcionId={}",
                cveId, puestoId, categoriaId, percepcionId);
        List<NominaMotorTabuladoresEntity> tabuladores = tabuladoresService.findTabuladorActualByParams(cveId, puestoId,
                categoriaId, percepcionId);
        return ResponseEntity.ok(tabuladores);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualiza un tabulador existente.")
    public ResponseEntity<NominaMotorTabuladoresEntity> updateTabulador(@PathVariable Long id,
            @RequestBody TabuladorUpdateDTO tabuladorUpdateDTO) {
        log.info("Actualizando tabulador con ID: {}", id);
        NominaMotorTabuladoresEntity tabuladorActualizado = tabuladoresService.updateTabulador(id, tabuladorUpdateDTO);
        return ResponseEntity.ok(tabuladorActualizado);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Elimina un tabulador por su ID.")
    public ResponseEntity<Void> deleteTabulador(@PathVariable Long id) {
        log.info("Eliminando tabulador con ID: {}", id);
        tabuladoresService.deleteTabulador(id);
        return ResponseEntity.noContent().build();
    }
}