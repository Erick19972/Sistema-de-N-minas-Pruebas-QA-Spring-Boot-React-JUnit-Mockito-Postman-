package rh.api.sistema.configuracion.nomina_recibos;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.multipart.MultipartFile;
import rh.core.persistence.model.RecibosNominaEntity;
import rh.core.persistence.repository.RecibosNominaRepository;
import org.springframework.http.HttpStatus;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Service
@Slf4j
public class NominaRecibosService {

    @Value("${documentos.ruta-base}")
    private String baseStoragePath;

    @Autowired
    private RecibosNominaRepository repo;

    public RecibosNominaEntity guardarRecibo(
            Integer idRegistroEmpleado,
            Integer idPlazaNomina,
            Integer numeroCheque,
            Date fechaPago,
            Date periodoInicial,
            Date periodoFinal,
            MultipartFile filePdf,
            MultipartFile fileXml
    ) throws IOException {
        log.info("Service: guardando recibo empleado={} cheque={} fechaPago={}",
                idRegistroEmpleado, numeroCheque, fechaPago);

        // Validaciones mínimas
        if (filePdf.isEmpty() || !filePdf.getOriginalFilename().toLowerCase().endsWith(".pdf")) {
            throw new IOException("El archivo PDF es inválido.");
        }
        if (fileXml.isEmpty() || !fileXml.getOriginalFilename().toLowerCase().endsWith(".xml")) {
            throw new IOException("El archivo XML es inválido.");
        }

        // Formatear fechaPago a YYYYMMDD
        String fechaStr = new SimpleDateFormat("yyyyMMdd").format(fechaPago);
        String baseName = fechaStr + numeroCheque;  // ej: "202507016789"

        // Construir rutas:
        // /opt/SIAPSEZ/.../registro_empleado_{id}/recibos_nomina/
        Path dirEmpleado = Paths.get(baseStoragePath,
                "registro_empleado_" + idRegistroEmpleado,
                "recibos_nomina");
        Files.createDirectories(dirEmpleado);

        // Definir nombres
        Path pdfPath = dirEmpleado.resolve(baseName + ".pdf");
        Path xmlPath = dirEmpleado.resolve(baseName + ".xml");

        // Guardar en disco
        Files.copy(filePdf.getInputStream(), pdfPath, StandardCopyOption.REPLACE_EXISTING);
        Files.copy(fileXml.getInputStream(), xmlPath, StandardCopyOption.REPLACE_EXISTING);

        // Persistir entidad
        RecibosNominaEntity e = new RecibosNominaEntity();
        e.setIdRegistroEmpleado(idRegistroEmpleado);
        e.setIdPlazaNomina(idPlazaNomina);
        e.setNumeroCheque(numeroCheque);
        e.setFechaPago(fechaPago);
        e.setPeriodoInicial(periodoInicial);
        e.setPeriodoFinal(periodoFinal);
        e.setRutaArchivoPdf(pdfPath.toString());
        e.setRutaArchivoXml(xmlPath.toString());
        e.setFechaCreacion(new Date());

        return repo.save(e);
    }

    public List<RecibosNominaEntity> obtenerTodos() {
        log.info("Service: obteniendo todos los recibos");
        return repo.findAll();
    }

    public RecibosNominaEntity obtenerPorId(Integer id) {
        log.info("Service: buscando recibo id={}", id);
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Recibo no encontrado: " + id));
    }

    public List<RecibosNominaEntity> obtenerPorRangoFechaPago(Date desde, Date hasta) {
        log.info("Service: buscando recibos entre {} y {}", desde, hasta);
        return repo.findByFechaPagoBetween(desde, hasta);
    }

    public String obtenerRutaPdf(Integer id) {
        RecibosNominaEntity e = obtenerPorId(id);
        if (e.getRutaArchivoPdf() == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "PDF no disponible para id " + id);
        }
        return e.getRutaArchivoPdf();
    }

    public String obtenerRutaXml(Integer id) {
        RecibosNominaEntity e = obtenerPorId(id);
        if (e.getRutaArchivoXml() == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "XML no disponible para id " + id);
        }
        return e.getRutaArchivoXml();
    }

    public RecibosNominaEntity actualizarRecibo(
            Integer id,
            Integer idRegistroEmpleado,
            Integer idPlazaNomina,
            Integer numeroCheque,
            Date fechaPago,
            Date periodoInicial,
            Date periodoFinal,
            MultipartFile filePdf,
            MultipartFile fileXml
    ) throws IOException {
        log.info("Service: actualizando recibo id={} empleado={} cheque={}", id, idRegistroEmpleado, numeroCheque);

        var e = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Recibo no encontrado: " + id));

        // Actualizar metadata
        e.setIdRegistroEmpleado(idRegistroEmpleado);
        e.setIdPlazaNomina(idPlazaNomina);
        e.setNumeroCheque(numeroCheque);
        e.setFechaPago(fechaPago);
        e.setPeriodoInicial(periodoInicial);
        e.setPeriodoFinal(periodoFinal);

        // Formato YYYYMMDD + numeroCheque
        String fechaStr = new SimpleDateFormat("yyyyMMdd").format(fechaPago);
        String baseName = fechaStr + numeroCheque;

        // Crear (o reutilizar) carpeta
        Path dir = Paths.get(baseStoragePath,
                "registro_empleado_" + idRegistroEmpleado,
                "recibos_nomina");
        Files.createDirectories(dir);

        // Reemplazar PDF si llega uno nuevo
        if (filePdf != null && !filePdf.isEmpty()) {
            // eliminar antiguo
            if (e.getRutaArchivoPdf() != null) {
                Files.deleteIfExists(Paths.get(e.getRutaArchivoPdf()));
            }
            Path pdfPath = dir.resolve(baseName + ".pdf");
            Files.copy(filePdf.getInputStream(), pdfPath, StandardCopyOption.REPLACE_EXISTING);
            e.setRutaArchivoPdf(pdfPath.toString());
        }

        // Reemplazar XML si llega uno nuevo
        if (fileXml != null && !fileXml.isEmpty()) {
            if (e.getRutaArchivoXml() != null) {
                Files.deleteIfExists(Paths.get(e.getRutaArchivoXml()));
            }
            Path xmlPath = dir.resolve(baseName + ".xml");
            Files.copy(fileXml.getInputStream(), xmlPath, StandardCopyOption.REPLACE_EXISTING);
            e.setRutaArchivoXml(xmlPath.toString());
        }

        return repo.save(e);
    }

    public void eliminarRecibo(Integer id) throws IOException {
        log.info("Service: eliminando recibo id={}", id);

        var e = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Recibo no encontrado: " + id));

        // Borrar archivos
        if (e.getRutaArchivoPdf() != null) {
            Files.deleteIfExists(Paths.get(e.getRutaArchivoPdf()));
        }
        if (e.getRutaArchivoXml() != null) {
            Files.deleteIfExists(Paths.get(e.getRutaArchivoXml()));
        }

        repo.delete(e);
    }
}
