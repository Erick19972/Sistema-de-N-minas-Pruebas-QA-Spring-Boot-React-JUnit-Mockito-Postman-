package rh.api.sistema.configuracion.centros_trabajo.dtos;

import java.io.File;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import rh.core.persistence.model.CentrosTrabajoCargaJobEntity;
import rh.core.persistence.model.MotorNominaCentroTrabajoEntity;
import rh.core.persistence.repository.CentrosTrabajoCargaJobRepository;
import rh.core.persistence.repository.MotorNominaCentroTrabajoRepository;

@Component
@Slf4j
public class CentroTrabajoAsyncProcessor {

    @Autowired
    private CentrosTrabajoCargaJobRepository jobRepo;

    @Autowired
    private MotorNominaCentroTrabajoRepository cctRepository;

    /**
     * Método público asíncrono llamado por el Service.
     * NO hay dependencia hacia el Service, así rompemos el ciclo.
     */
    @Async
    public void processAsync(String jobId, String filePath, boolean actualizarSiExiste, Integer tipoCctDefault) {
        CentrosTrabajoCargaJobEntity job = jobRepo.findById(jobId).orElse(null);
        if (job == null) return;

        job.setEstado("RUNNING");
        job.setMensaje("Procesando...");
        jobRepo.save(job);

        final int BATCH_SIZE = 500;
        List<RowData> buffer = new ArrayList<>(BATCH_SIZE);

        AtomicInteger total = new AtomicInteger();
        AtomicInteger insertados = new AtomicInteger();
        AtomicInteger actualizados = new AtomicInteger();
        AtomicInteger duplicados = new AtomicInteger();
        AtomicInteger conError = new AtomicInteger();

        try (Workbook wb = new XSSFWorkbook(new File(filePath))) {
            Sheet sheet = wb.getSheetAt(0);
            if (sheet == null) throw new IllegalArgumentException("La hoja 0 no existe.");

            // Encabezados normalizados
            Row header = sheet.getRow(sheet.getFirstRowNum());
            Map<String, Integer> idx = new HashMap<>();
            for (Cell c : header) {
                String h = getCellAsString(c);
                if (StringUtils.isBlank(h)) continue;
                String norm = h.split(",", 2)[0].trim().toUpperCase(Locale.ROOT);
                idx.put(norm, c.getColumnIndex());
            }
            requireHeader(idx, "CLAVECCT");

            int firstDataRow = sheet.getFirstRowNum() + 1;
            for (int r = firstDataRow; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) continue;
                total.incrementAndGet();

                try {
                    String clave = read(idx, row, "CLAVECCT");
                    if (StringUtils.isBlank(clave)) {
                        conError.incrementAndGet();
                        continue;
                    }

                    RowData rd = new RowData();
                    rd.claveCct = clave.trim();
                    rd.tipoCctId = tipoCctDefault; // validado en Service
                    rd.cctAlmacen = read(idx, row, "CCT_ALMACE");
                    rd.almace     = read(idx, row, "ALMACEN");
                    rd.cctSerreg  = read(idx, row, "CCT_SERREG");
                    rd.serreg     = read(idx, row, "SERREG");
                    rd.cctSector  = read(idx, row, "CCT_SECTOR");
                    rd.sector     = read(idx, row, "SECTOR");
                    rd.cctZona    = read(idx, row, "CCT_ZONA");
                    rd.zonaEscolar= read(idx, row, "ZONAESCOLA");
                    rd.nombre     = read(idx, row, "NOMBRECT");
                    rd.colonia    = read(idx, row, "COLONIA");
                    rd.localidad  = read(idx, row, "LOCALIDAD");
                    rd.municipio  = read(idx, row, "MUNICIPIO");
                    rd.codPostal  = read(idx, row, "CODPOST");
                    rd.estatus    = read(idx, row, "STATUS");

                    buffer.add(rd);
                    if (buffer.size() >= BATCH_SIZE) {
                        BatchResult br = saveBatch(buffer, actualizarSiExiste);
                        insertados.addAndGet(br.insertados);
                        actualizados.addAndGet(br.actualizados);
                        duplicados.addAndGet(br.duplicados);
                        conError.addAndGet(br.conError);
                        buffer.clear();

                        updateProgress(jobId, "RUNNING", "Procesando... (" + total.get() + " leídas)",
                                total, insertados, actualizados, duplicados, conError);
                    }
                } catch (Exception exRow) {
                    conError.incrementAndGet();
                    log.warn("Error en fila {}: {}", (r + 1), exRow.getMessage());
                }
            }

            if (!buffer.isEmpty()) {
                BatchResult br = saveBatch(buffer, actualizarSiExiste);
                insertados.addAndGet(br.insertados);
                actualizados.addAndGet(br.actualizados);
                duplicados.addAndGet(br.duplicados);
                conError.addAndGet(br.conError);
            }

            job = jobRepo.findById(jobId).orElse(job);
            job.setEstado("SUCCESS");
            job.setMensaje("Terminado");
            job.setTotalLeidas(total.get());
            job.setInsertados(insertados.get());
            job.setActualizados(actualizados.get());
            job.setDuplicados(duplicados.get());
            job.setConError(conError.get());
            job.setFin(Instant.now());
            jobRepo.save(job);

        } catch (Exception e) {
            log.error("Fallo job {}: {}", jobId, e.getMessage(), e);
            job = jobRepo.findById(jobId).orElse(job);
            job.setEstado("FAILED");
            job.setMensaje("Error: " + e.getMessage());
            job.setTotalLeidas(total.get());
            job.setInsertados(insertados.get());
            job.setActualizados(actualizados.get());
            job.setDuplicados(duplicados.get());
            job.setConError(conError.get());
            job.setFin(Instant.now());
            jobRepo.save(job);
        }
    }

    // ---- Persistencia por lotes, con transacción propia ----
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public BatchResult saveBatch(List<RowData> rows, boolean actualizarSiExiste) {
        int ins = 0, act = 0, dup = 0, err = 0;
        List<MotorNominaCentroTrabajoEntity> toSave = new ArrayList<>(rows.size());

        for (RowData rd : rows) {
            try {
                Optional<MotorNominaCentroTrabajoEntity> opt = cctRepository.findFirstByClaveCct(rd.claveCct);
                boolean exists = opt.isPresent();

                if (exists && !actualizarSiExiste) {
                    dup++;
                    continue;
                }

                MotorNominaCentroTrabajoEntity e = exists ? opt.get() : new MotorNominaCentroTrabajoEntity();
                e.setClaveCct(rd.claveCct);

                Integer effectiveTipoId = rd.tipoCctId != null ? rd.tipoCctId : e.getTipoCctId();
                if (effectiveTipoId == null || effectiveTipoId <= 0) {
                    err++;
                    log.warn("Error en batch para clave {}: tipo_centro_trabajo_id inválido ({})", rd.claveCct, effectiveTipoId);
                    continue; // evitamos violar FK
                }
                e.setTipoCctId(effectiveTipoId);

                set(e::setCctAlmacen, rd.cctAlmacen);
                set(e::setAlmace, rd.almace);
                set(e::setCctSerreg, rd.cctSerreg);
                set(e::setSerreg, rd.serreg);
                set(e::setCctSector, rd.cctSector);
                set(e::setSector, rd.sector);
                set(e::setCctZona, rd.cctZona);
                set(e::setZonaEscolar, rd.zonaEscolar);
                set(e::setNombre, rd.nombre);
                set(e::setColonia, rd.colonia);
                set(e::setLocalidad, rd.localidad);
                set(e::setMunicipio, rd.municipio);
                set(e::setCodPostal, rd.codPostal);
                set(e::setEstatus, rd.estatus);

                if (rd.estatus != null) {
                    String st = rd.estatus.trim();
                    e.setHabilitado(("A".equalsIgnoreCase(st) || "1".equalsIgnoreCase(st)) ? "S" : "N");
                }

                toSave.add(e);
                if (!exists) ins++; else act++;
            } catch (Exception ex) {
                err++;
                log.warn("Error en batch para clave {}: {}", rd.claveCct, ex.getMessage());
            }
        }

        if (!toSave.isEmpty()) {
            cctRepository.saveAll(toSave);
            cctRepository.flush();
        }

        return new BatchResult(ins, act, dup, err);
    }

    // ---- Utilidades internas (aisladas del Service) ----
    private static void requireHeader(Map<String, Integer> idx, String key) {
        if (!idx.containsKey(key)) throw new IllegalArgumentException("Falta encabezado requerido: " + key);
    }
    private static String read(Map<String, Integer> idx, Row row, String key) {
        if (!idx.containsKey(key)) return null;
        Cell cell = row.getCell(idx.get(key), Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
        return getCellAsString(cell);
    }
    private static String getCellAsString(Cell cell) {
        if (cell == null) return null;
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> {
                if (DateUtil.isCellDateFormatted(cell)) yield String.valueOf(cell.getDateCellValue().getTime());
                double d = cell.getNumericCellValue();
                yield (Math.floor(d) == d) ? String.valueOf((long) d) : String.valueOf(d);
            }
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> {
                try { yield cell.getStringCellValue(); }
                catch (Exception e) { yield String.valueOf(cell.getNumericCellValue()); }
            }
            default -> null;
        };
    }
    private static void set(Consumer<String> setter, String val) {
        if (val != null) setter.accept(val.trim());
    }

    private void updateProgress(String jobId, String estado, String mensaje,
                                AtomicInteger total, AtomicInteger ins, AtomicInteger act,
                                AtomicInteger dup, AtomicInteger err) {
        CentrosTrabajoCargaJobEntity j = jobRepo.findById(jobId).orElse(null);
        if (j == null) return;
        j.setEstado(estado);
        j.setMensaje(mensaje);
        j.setTotalLeidas(total.get());
        j.setInsertados(ins.get());
        j.setActualizados(act.get());
        j.setDuplicados(dup.get());
        j.setConError(err.get());
        jobRepo.save(j);
    }

    // Tipos auxiliares internos
    public static class RowData {
        String claveCct;
        Integer tipoCctId;
        String cctAlmacen; String almace;
        String cctSerreg;  String serreg;
        String cctSector;  String sector;
        String cctZona;    String zonaEscolar;
        String nombre;     String colonia; String localidad; String municipio; String codPostal; String estatus;
    }
    public record BatchResult(int insertados, int actualizados, int duplicados, int conError) {}
}
