package rh.api.sistema.configuracion.nomina_motor_tipo_tabulador;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import rh.api.sistema.configuracion.nomina_motor_utilerias.CargaTabuladorBatchService;
import rh.api.sistema.configuracion.nomina_motor_utilerias.dtos.TipoTabuladorRequest;
import rh.core.persistence.model.NominaMotorTipoTabuladorEntity;
import rh.core.persistence.model.TipoTabuladorEntity;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@CrossOrigin(origins = "${cors.allowed-origins}")
@RestController
@RequestMapping("/api/tipo-tabuladores")
@RequiredArgsConstructor
public class TipoTabuladorController {

    private final TipoTabuladorService service;

    @Autowired
    private CargaTabuladorBatchService batchService;

    // GET /api/tipo-tabuladores
    @GetMapping
    public ResponseEntity<List<TipoTabuladorEntity>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    // GET /api/tipo-tabuladores/{id}
    @GetMapping("/{id}")
    public ResponseEntity<TipoTabuladorEntity> getById(@PathVariable Long id) {
        return service.getById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // GET /api/tipo-tabuladores/buscar?nombre=...
    @GetMapping("/buscar")
    public ResponseEntity<TipoTabuladorEntity> getByNombre(@RequestParam("nombre") String nombre) {
        return service.getByNombreIgnoreCase(nombre)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/tipo-tabulador")
    @Operation(summary = "Dar de alta un tipo de tabulador")
    public ResponseEntity<String> crearTipoTabulador(@RequestBody TipoTabuladorRequestDos request) {
        service.crearTipoTabulador(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("Tipo de tabulador creado exitosamente");
    }

    @PostMapping(path = "/tipo-tabulador/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Crear tipo de tabulador y subir archivo para procesamiento")
    public ResponseEntity<Map<String, Object>> crearYProcesar(
            @RequestPart("payload") String payloadJson,
            @RequestPart("file") MultipartFile file) throws IOException {

        // Si quieres, puedes dejar el JavaTimeModule; ya no es necesario con Integer,
        // pero no estorba
        ObjectMapper mapper = new ObjectMapper();
        mapper.findAndRegisterModules(); // registra módulos disponibles (incluye JavaTime si está)

        // 👇 Usa el DTO con Integer: tipoId, desde, hasta, usuarioIdCreacion, etc.
        TipoTabuladorRequestDos payload = mapper.readValue(payloadJson, TipoTabuladorRequestDos.class);

        // Crea el tipo y obtiene el ID generado
        NominaMotorTipoTabuladorEntity tipo = service.crearTipoTabulador(payload);
        Integer tipoTabuladorId = tipo.getId();

        // Dispara el procesamiento batch del archivo
        String procesoId = batchService.iniciarCarga(file, tipoTabuladorId);

        // ← Mismo formato de respuesta (Map JSON)
        return ResponseEntity.ok(Map.of(
                "mensaje", "Tipo creado y archivo recibido; procesamiento en curso",
                "tipoTabuladorId", tipoTabuladorId,
                "procesoId", procesoId));
    }

    @GetMapping("/tipo-tabulador")
    @Operation(summary = "Listar todos los tipos de tabulador")
    public ResponseEntity<List<NominaMotorTipoTabuladorEntity>> listarTiposTabulador() {
        List<NominaMotorTipoTabuladorEntity> tipos = service.listarTiposTabulador();

        if (tipos.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(tipos);
    }

    @Operation(summary = "Obtener filas de tabulador por tipo de nómina")
    @GetMapping("/tabulador/tipo-nomina/{tipoNominaId}")
    public ResponseEntity<?> obtenerTabuladorPorTipoNomina(
            @PathVariable Integer tipoNominaId) {
        try {
            Map<String, Object> resultado = service.obtenerPorTipoNomina(tipoNominaId);
            return ResponseEntity.ok(Map.of(
                    "message", "Datos obtenidos correctamente",
                    "data", resultado));
        } catch (EntityNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", ex.getMessage()));
        }
    }

    @GetMapping("/Filtrartabuladores")
    public List<NominaMotorTipoTabuladorEntity> listar(@RequestParam(required = false) String tipo) {
        return service.listarFiltrados(tipo);
    }
}
