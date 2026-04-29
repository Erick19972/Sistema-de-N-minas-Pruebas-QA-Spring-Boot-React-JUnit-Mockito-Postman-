package rh.api.sistema.configuracion.documentos_adicionales_empleado;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import rh.core.persistence.model.DocumentosAdicionalesEmpleadoEntity;
import rh.core.persistence.repository.DocumentosAdicionalesEmpleadoRepository;

import java.io.IOException;
import java.nio.file.*;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Service
@Slf4j
public class DocumentosAdicionalesEmpleadoService {

    @Value("${documentos.ruta-base}")
    private String baseStoragePath;

    private final DocumentosAdicionalesEmpleadoRepository repo;

    public DocumentosAdicionalesEmpleadoService(DocumentosAdicionalesEmpleadoRepository repo) {
        this.repo = repo;
    }

    public DocumentosAdicionalesEmpleadoEntity crear(
            Integer idNumeroEmpleado,
            String numeroEmpleado,
            Integer tipoDocumentoId,
            Double monto,
            Long usuarioCargaId,
            MultipartFile archivo
    ) throws IOException {
        log.info("Service: crear documento adicional empleadoId={} tipoDoc={}", idNumeroEmpleado, tipoDocumentoId);

        validarArchivoNoVacio(archivo);

        // Carpeta: /.../registro_empleado_{id}/documentos_adicionales/
        Path dirEmpleado = Paths.get(
                baseStoragePath,
                "registro_empleado_" + idNumeroEmpleado,
                "documentos_adicionales"
        );
        Files.createDirectories(dirEmpleado);

        String ts = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String ext = obtenerExtension(archivo.getOriginalFilename()); // p. ej.: ".pdf"
        String fileName = ts + "_tipo_" + (tipoDocumentoId != null ? tipoDocumentoId : "NA") + ext;

        Path destino = dirEmpleado.resolve(fileName);
        Files.copy(archivo.getInputStream(), destino, StandardCopyOption.REPLACE_EXISTING);

        DocumentosAdicionalesEmpleadoEntity e = new DocumentosAdicionalesEmpleadoEntity();
        e.setIdNumeroEmpleado(idNumeroEmpleado);
        e.setNumeroEmpleado(numeroEmpleado);
        e.setTipoDocumentoId(tipoDocumentoId);
        e.setMonto(monto);
        e.setUsuarioCargaId(usuarioCargaId);
        e.setRutaArchivo(destino.toString());
        e.setFechaCarga(new Timestamp(System.currentTimeMillis()));

        return repo.save(e);
    }

    public DocumentosAdicionalesEmpleadoEntity obtenerPorId(Integer id) {
        return repo.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Documento no encontrado: " + id));
    }

    public List<DocumentosAdicionalesEmpleadoEntity> listarTodos() {
        return repo.findAll();
    }

    public List<DocumentosAdicionalesEmpleadoEntity> listarPorEmpleado(Integer idNumeroEmpleado) {
        return repo.findByIdNumeroEmpleado(idNumeroEmpleado);
    }

    public List<DocumentosAdicionalesEmpleadoEntity> listarPorTipo(Integer tipoDocumentoId) {
        return repo.findByTipoDocumentoId(tipoDocumentoId);
    }

    public List<DocumentosAdicionalesEmpleadoEntity> listarPorRangoFecha(Date desde, Date hasta) {
        Timestamp d = (desde != null) ? new Timestamp(desde.getTime()) : null;
        Timestamp h = (hasta  != null) ? new Timestamp(hasta.getTime())  : null;
        return repo.findByFechaCargaBetween(d, h);
    }

    public DocumentosAdicionalesEmpleadoEntity actualizar(
            Integer id,
            Integer idNumeroEmpleado,
            String numeroEmpleado,
            Integer tipoDocumentoId,
            Double monto,
            Long usuarioCargaId,
            MultipartFile archivo
    ) throws IOException {
        log.info("Service: actualizar documento id={} empleadoId={}", id, idNumeroEmpleado);

        var e = obtenerPorId(id);

        if (idNumeroEmpleado != null) e.setIdNumeroEmpleado(idNumeroEmpleado);
        if (numeroEmpleado   != null) e.setNumeroEmpleado(numeroEmpleado);
        if (tipoDocumentoId  != null) e.setTipoDocumentoId(tipoDocumentoId);
        if (monto            != null) e.setMonto(monto);
        if (usuarioCargaId   != null) e.setUsuarioCargaId(usuarioCargaId);

        if (archivo != null && !archivo.isEmpty()) {
            if (e.getRutaArchivo() != null) {
                try { Files.deleteIfExists(Paths.get(e.getRutaArchivo())); } catch (Exception ex) {
                    log.warn("No se pudo borrar archivo anterior: {}", e.getRutaArchivo(), ex);
                }
            }

            Path dirEmpleado = Paths.get(
                    baseStoragePath,
                    "registro_empleado_" + e.getIdNumeroEmpleado(),
                    "documentos_adicionales"
            );
            Files.createDirectories(dirEmpleado);

            String ts = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String ext = obtenerExtension(archivo.getOriginalFilename());
            String fileName = ts + "_tipo_" + (e.getTipoDocumentoId() != null ? e.getTipoDocumentoId() : "NA") + ext;

            Path destino = dirEmpleado.resolve(fileName);
            Files.copy(archivo.getInputStream(), destino, StandardCopyOption.REPLACE_EXISTING);
            e.setRutaArchivo(destino.toString());
        }

        e.setFechaCarga(new Timestamp(System.currentTimeMillis()));

        return repo.save(e);
    }

    public void eliminar(Integer id) throws IOException {
        var e = obtenerPorId(id);
        if (e.getRutaArchivo() != null) {
            try { Files.deleteIfExists(Paths.get(e.getRutaArchivo())); } catch (Exception ex) {
                log.warn("No se pudo borrar archivo físico para id={}: {}", id, e.getRutaArchivo(), ex);
            }
        }
        repo.delete(e);
    }

    @Transactional(readOnly = true)
    public List<DocumentosAdicionalesEmpleadoEntity> getPorEmpleado(Integer idNumeroEmpleado) {
        return repo.findByIdNumeroEmpleado(idNumeroEmpleado);
    }

    @Transactional(readOnly = true)
    public List<DocumentosAdicionalesEmpleadoEntity> getPorTipo(Integer tipoDocumentoId) {
        return repo.findByTipoDocumentoId(tipoDocumentoId);
    }

    @Transactional(readOnly = true)
    public List<DocumentosAdicionalesEmpleadoEntity> getPorEmpleadoYTipo(
            Integer idNumeroEmpleado, Integer tipoDocumentoId) {
        return repo.findByIdNumeroEmpleadoAndTipoDocumentoId(idNumeroEmpleado, tipoDocumentoId);
    }

    @Transactional(readOnly = true)
    public String obtenerRutaPorEmpleadoYTipo(Integer idNumeroEmpleado, Integer tipoDocumentoId) {
        return repo.findTopByIdNumeroEmpleadoAndTipoDocumentoIdOrderByFechaCargaDesc(idNumeroEmpleado, tipoDocumentoId)
                .map(doc -> {
                    String ruta = doc.getRutaArchivo();
                    if (ruta == null || ruta.isBlank()) {
                        throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                                "Documento sin ruta física para empleado=" + idNumeroEmpleado + " tipo=" + tipoDocumentoId);
                    }
                    if (!Files.exists(Paths.get(ruta))) {
                        throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                                "Archivo no encontrado en disco: " + ruta);
                    }
                    return ruta;
                })
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No hay documentos para empleado=" + idNumeroEmpleado + " y tipo=" + tipoDocumentoId));
    }

    public String obtenerRutaArchivo(Integer id) {
        var e = obtenerPorId(id);
        if (e.getRutaArchivo() == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Archivo no disponible para id " + id);
        }
        return e.getRutaArchivo();
    }

    // ===== helpers =====

    private void validarArchivoNoVacio(MultipartFile f) {
        if (f == null || f.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Archivo requerido.");
        }
    }

    private String obtenerExtension(String originalName) {
        if (originalName == null) return "";
        int idx = originalName.lastIndexOf('.');
        return (idx >= 0) ? originalName.substring(idx) : "";
    }
}
