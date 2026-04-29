package rh.api.sistema.configuracion.documentos;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import rh.api.sistema.configuracion.documentos.DTOs.ImagenBase64ResponseDto;
import rh.core.persistence.model.ImagenesSistemaEntity;
import rh.core.persistence.model.TipoUsoImagenesSistemaEntity;
import rh.core.persistence.repository.ImagenesSistemaRepository;
import rh.core.persistence.repository.TipoUsoImagenesSistemaRepository;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.List;

@Service
@Slf4j
public class ImagenesSistemaService {

    private final Path rootLocation;
    private final TipoUsoImagenesSistemaRepository tipoUsoRepo;
    private final ImagenesSistemaRepository imagenRepo;

    public ImagenesSistemaService(
            @Value("${imagenes.sistema.ruta-base}") String rutaCarga,
            TipoUsoImagenesSistemaRepository tipoUsoRepo,
            ImagenesSistemaRepository imagenRepo) {
        this.rootLocation = Paths.get(rutaCarga).toAbsolutePath().normalize();
        this.tipoUsoRepo = tipoUsoRepo;
        this.imagenRepo = imagenRepo;
    }

    public ImagenesSistemaEntity guardarImagen(
            MultipartFile file,
            Integer tipoUsoId,
            Integer usuarioId,
            String titulo,
            String descripcion,
            Boolean esLink,
            String urlLink
    ) throws IOException {
        TipoUsoImagenesSistemaEntity tipoUso = tipoUsoRepo.findById(tipoUsoId)
                .orElseThrow(() -> new IllegalArgumentException("Tipo de uso no encontrado: " + tipoUsoId));

        // Extraer extensión original
        String original = StringUtils.cleanPath(file.getOriginalFilename());
        String ext = "";
        int p = original.lastIndexOf('.');
        if (p >= 0)
            ext = original.substring(p);

        // Nombre unico
        String filename = tipoUso.getNombreArchivo()
                + "_" + System.currentTimeMillis()
                + ext;

        // Asegurar directorio
        Files.createDirectories(rootLocation);
        Path destino = rootLocation.resolve(filename);

        file.transferTo(destino.toFile());
        log.info("Imagen guardada en: {}", destino);

        ImagenesSistemaEntity entidad = new ImagenesSistemaEntity();
        entidad.setUsuarioId(usuarioId);
        entidad.setHabilitado(true);
        entidad.setPath(destino.toString());
        entidad.setTipoUsoId(tipoUsoId);
        entidad.setTitulo(titulo);
        entidad.setDescripcion(descripcion);
        entidad.setEsLink(esLink != null ? esLink : false);
        entidad.setUrlLink(urlLink);
        return imagenRepo.save(entidad);
    }

    public ImagenesSistemaEntity actualizarImagen(
            Integer id,
            MultipartFile file,
            String titulo,
            String descripcion,
            Boolean esLink,
            String urlLink
    ) throws IOException {
        ImagenesSistemaEntity entidad = imagenRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Imagen no encontrada: " + id));
        try {
            Files.deleteIfExists(Paths.get(entidad.getPath()));
        } catch (IOException e) {
            log.warn("No se pudo borrar {}: {}", entidad.getPath(), e.getMessage());
        }

        TipoUsoImagenesSistemaEntity tipoUso = tipoUsoRepo.findById(entidad.getTipoUsoId())
                .orElseThrow(
                        () -> new IllegalArgumentException("Tipo de uso no encontrado: " + entidad.getTipoUsoId()));

        String original = StringUtils.cleanPath(file.getOriginalFilename());
        String ext = "";
        int p = original.lastIndexOf('.');
        if (p >= 0)
            ext = original.substring(p);

        String filename = tipoUso.getNombreArchivo()
                + "_" + System.currentTimeMillis()
                + ext;

        Files.createDirectories(rootLocation);
        Path destino = rootLocation.resolve(filename);
        file.transferTo(destino.toFile());
        log.info("Nueva imagen guardada en: {}", destino);

        entidad.setPath(destino.toString());

        if (titulo != null)       entidad.setTitulo(titulo);
        if (descripcion != null)   entidad.setDescripcion(descripcion);
        if (esLink != null)        entidad.setEsLink(esLink);
        if (urlLink != null)       entidad.setUrlLink(urlLink);

        return imagenRepo.save(entidad);
    }

    public List<ImagenesSistemaEntity> obtenerTodasImagenesHabilitadas() {
        return imagenRepo.findByHabilitadoTrue();
    }

    public ImagenBase64ResponseDto obtenerImagenBase64(Integer id) throws IOException {
        ImagenesSistemaEntity entidad = imagenRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Imagen no encontrada: " + id));

        Path file = Paths.get(entidad.getPath());
        if (!Files.exists(file) || !Files.isReadable(file)) {
            throw new IllegalArgumentException("No se puede leer el archivo en: " + entidad.getPath());
        }

        byte[] bytes = Files.readAllBytes(file);
        String base64 = Base64.getEncoder().encodeToString(bytes);

        // Extraer nombre de archivo original
        String filename = file.getFileName().toString();

        return new ImagenBase64ResponseDto(entidad.getId(), filename, base64);
    }

    public Resource cargarImagenResource(Integer id) throws MalformedURLException {
        ImagenesSistemaEntity entidad = imagenRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Imagen no encontrada: " + id));

        Path file = Paths.get(entidad.getPath());
        if (!Files.exists(file) || !Files.isReadable(file)) {
            throw new IllegalArgumentException("No se puede leer el archivo en: " + entidad.getPath());
        }
        return new UrlResource(file.toUri());
    }

    public List<TipoUsoImagenesSistemaEntity> getAllTiposUso() {
        return tipoUsoRepo.findAll();
    }

    public TipoUsoImagenesSistemaEntity getTipoUsoById(Integer id) {
        return tipoUsoRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Tipo de uso no encontrado: " + id));
    }

    public TipoUsoImagenesSistemaEntity createTipoUso(TipoUsoImagenesSistemaEntity nuevo) {
        return tipoUsoRepo.save(nuevo);
    }

    public TipoUsoImagenesSistemaEntity updateTipoUso(Integer id, TipoUsoImagenesSistemaEntity cambios) {
        TipoUsoImagenesSistemaEntity existente = getTipoUsoById(id);
        existente.setUsoDescripcion(cambios.getUsoDescripcion());
        existente.setNombreArchivo(cambios.getNombreArchivo());
        existente.setAlto(cambios.getAlto());
        existente.setAncho(cambios.getAncho());
        existente.setNombrePantalla(cambios.getNombrePantalla());
        existente.setNombreSeccion(cambios.getNombreSeccion());

        return tipoUsoRepo.save(existente);
    }


    public void deleteTipoUso(Integer id) {
        TipoUsoImagenesSistemaEntity existente = getTipoUsoById(id);
        tipoUsoRepo.delete(existente);
    }

    /**
     * marca la imagen como no habilitada (habilitado = false).
     */
    public ImagenesSistemaEntity eliminarImagen(Integer id) {
        ImagenesSistemaEntity entidad = imagenRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Imagen no encontrada: " + id));
        entidad.setHabilitado(false);
        ImagenesSistemaEntity actualizada = imagenRepo.save(entidad);
        log.info("Imagen {} deshabilitada", id);
        return actualizada;
    }

}
