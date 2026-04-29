package rh.api.sistema.configuracion.documentos;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import rh.api.sistema.configuracion.documentos.DTOs.ImagenBase64ResponseDto;
import rh.api.sistema.configuracion.documentos.DTOs.ImagenSistemaResponseDto;
import rh.core.persistence.model.ImagenesSistemaEntity;
import rh.core.persistence.model.TipoUsoImagenesSistemaEntity;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "${cors.allowed-origins}")
@RestController
@RequestMapping("/documentos/sistema/imagenes")
@Tag(name = "ImagenesSistema")
@Slf4j
public class ImagenesSistemaController {

    private final ImagenesSistemaService servicio;

    public ImagenesSistemaController(ImagenesSistemaService servicio) {
        this.servicio = servicio;
    }

    /**
     * Guarda una imagen.
     * 
     * @param file
     * @param tipoUsoId
     * @param usuarioId
     * @return
     * @throws IOException
     */
    @PostMapping
    @Operation(summary = "Sube una imagen con metadata")
    public ResponseEntity<ImagenSistemaResponseDto> subirImagen(
            @RequestParam("file") MultipartFile file,
            @RequestParam("tipoUsoId") Integer tipoUsoId,
            @RequestParam("usuarioId") Integer usuarioId,
            @RequestParam(value="titulo",      required=false) String titulo,
            @RequestParam(value="descripcion", required=false) String descripcion,
            @RequestParam(value="esLink",      required=false) Boolean esLink,
            @RequestParam(value="urlLink",     required=false) String urlLink
    ) throws IOException {
        ImagenesSistemaEntity guardada = servicio.guardarImagen(
                file, tipoUsoId, usuarioId,
                titulo, descripcion, esLink, urlLink
        );
        ImagenSistemaResponseDto dto = new ImagenSistemaResponseDto(
                guardada.getId(),
                guardada.getPath(),
                guardada.getFechaCarga(),
                guardada.getTipoUsoId(),
                guardada.getUsuarioId(),
                guardada.getHabilitado(),
                guardada.getTitulo(),
                guardada.getDescripcion(),
                guardada.getEsLink(),
                guardada.getUrlLink()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }


    /**
     * Actualiza una imagen existente.
     * 
     * @param id
     * @param file
     * @return
     * @throws IOException
     */
    @PutMapping("/{id}")
    @Operation(summary = "Actualiza imagen y metadata")
    public ResponseEntity<ImagenSistemaResponseDto> actualizarImagen(
            @PathVariable Integer id,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value="titulo",      required=false) String titulo,
            @RequestParam(value="descripcion", required=false) String descripcion,
            @RequestParam(value="esLink",      required=false) Boolean esLink,
            @RequestParam(value="urlLink",     required=false) String urlLink
    ) throws IOException {
        ImagenesSistemaEntity actualizada = servicio.actualizarImagen(
                id, file, titulo, descripcion, esLink, urlLink
        );
        ImagenSistemaResponseDto dto = new ImagenSistemaResponseDto(
                actualizada.getId(),
                actualizada.getPath(),
                actualizada.getFechaCarga(),
                actualizada.getTipoUsoId(),
                actualizada.getUsuarioId(),
                actualizada.getHabilitado(),
                actualizada.getTitulo(),
                actualizada.getDescripcion(),
                actualizada.getEsLink(),
                actualizada.getUrlLink()
        );
        return ResponseEntity.ok(dto);
    }

    /**
     * Elimina un tipo de uso
     * Cambia habilotado de true a false.
     * 
     * @param id
     * @return
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Deshabilita una imagen (soft delete)")
    public ResponseEntity<Map<String, Object>> eliminarImagen(
            @PathVariable Integer id) {
        ImagenesSistemaEntity result = servicio.eliminarImagen(id);
        Map<String, Object> resp = new HashMap<>();
        resp.put("mensaje", "Imagen deshabilitada correctamente");
        resp.put("data", result);
        return ResponseEntity.ok(resp);
    }

    @GetMapping
    @Operation(summary = "Lista todas las imágenes habilitadas")
    public ResponseEntity<Map<String, Object>> obtenerTodasImagenes() {
        List<ImagenesSistemaEntity> imagenes = servicio.obtenerTodasImagenesHabilitadas();
        Map<String, Object> resp = new HashMap<>();
        resp.put("mensaje", "Imágenes obtenidas correctamente");
        resp.put("data", imagenes);
        return ResponseEntity.ok(resp);
    }

    /**
     * Obtiene la imagen en Base64 o como blob (binario), según el parámetro
     * tipo-vista.
     * GET /imagenes/{id}/base64?tipo-vista=blob
     * GET /imagenes/{id}/base64 (por defecto Base64)
     */
    @GetMapping("/{id}/base64")
    @Operation(summary = "Devuelve la imagen en Base64 o como blob si tipo-vista=blob")
    public ResponseEntity<?> obtenerImagen(
            @PathVariable("id") Integer idImagen,
            @RequestParam(value = "tipo-vista", required = false) String tipoVista)
            throws IOException, MalformedURLException {

        if ("blob".equalsIgnoreCase(tipoVista)) {
            // devolvemos el binario
            Resource resource = servicio.cargarImagenResource(idImagen);
            Path file = Paths.get(resource.getURI());
            String contentType = Files.probeContentType(file);
            if (contentType == null)
                contentType = "application/octet-stream";

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .body(resource);
        }

        // por defecto, Base64
        ImagenBase64ResponseDto dto = servicio.obtenerImagenBase64(idImagen);
        Map<String, Object> resp = new HashMap<>();
        resp.put("mensaje", "Imagen obtenida correctamente");
        resp.put("data", dto);
        return ResponseEntity.ok(resp);
    }

    /**
     * Obtiene todos los tipos de uso.
     * 
     * @return
     */
    @GetMapping("/tipo-uso-imagenes-sistema")
    @Operation(summary = "Lista todos los tipos de uso de imágenes")
    public ResponseEntity<Map<String, Object>> getAllTiposUso() {
        List<TipoUsoImagenesSistemaEntity> lista = servicio.getAllTiposUso();
        Map<String, Object> resp = new HashMap<>();
        resp.put("mensaje", "Tipos de uso obtenidos correctamente");
        resp.put("data", lista);
        return ResponseEntity.ok(resp);
    }

    /**
     * Obtiene un tipo de uso por id.
     * 
     * @param id
     * @return
     */
    @GetMapping("/tipo-uso-imagenes-sistema/{id}")
    @Operation(summary = "Obtiene un tipo de uso por ID")
    public ResponseEntity<Map<String, Object>> getTipoUsoById(
            @PathVariable Integer id) {
        TipoUsoImagenesSistemaEntity tipo = servicio.getTipoUsoById(id);
        Map<String, Object> resp = new HashMap<>();
        resp.put("mensaje", "Tipo de uso obtenido correctamente");
        resp.put("data", tipo);
        return ResponseEntity.ok(resp);
    }

    /**
     * Guarda un tipo de uso.
     * 
     * @param nuevo
     * @return
     */
    @PostMapping("/tipo-uso-imagenes-sistema")
    @Operation(summary = "Crea un nuevo tipo de uso de imagen")
    public ResponseEntity<Map<String, Object>> createTipoUso(
            @RequestBody TipoUsoImagenesSistemaEntity nuevo) {
        TipoUsoImagenesSistemaEntity creado = servicio.createTipoUso(nuevo);
        Map<String, Object> resp = new HashMap<>();
        resp.put("mensaje", "Tipo de uso creado exitosamente");
        return ResponseEntity.status(HttpStatus.CREATED).body(resp);
    }

    /**
     * Actualiza un tipo de uso existente.
     * 
     * @param id
     * @param cambios
     * @return
     */
    @PutMapping("/tipo-uso-imagenes-sistema/{id}")
    @Operation(summary = "Actualiza un tipo de uso existente")
    public ResponseEntity<Map<String, Object>> updateTipoUso(
            @PathVariable Integer id,
            @RequestBody TipoUsoImagenesSistemaEntity cambios) {
        TipoUsoImagenesSistemaEntity actualizado = servicio.updateTipoUso(id, cambios);
        Map<String, Object> resp = new HashMap<>();
        resp.put("mensaje", "Tipo de uso actualizado exitosamente");
        return ResponseEntity.ok(resp);
    }

    /**
     * Elimina un tipo de uso imagen sistema.
     * 
     * @param id
     * @return
     */
    @DeleteMapping("/tipo-uso-imagenes-sistema/{id}")
    @Operation(summary = "Elimina un tipo de uso por ID")
    public ResponseEntity<Map<String, Object>> deleteTipoUso(@PathVariable Integer id) {
        servicio.deleteTipoUso(id);
        Map<String, Object> resp = new HashMap<>();
        resp.put("mensaje", "Tipo de uso eliminado exitosamente");
        return ResponseEntity.ok(resp);
    }
}
