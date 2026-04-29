package rh.api.sistema.configuracion.nomina_motor_tabuladores;

import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.repository.query.Param;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import rh.api.sistema.configuracion.nomina_motor_tabuladores.dto.*;
import rh.api.sistema.configuracion.nomina_motor_tabuladores.specification.NominaMotorTabuladoresSpecification;
import rh.api.sistema.configuracion.nomina_motor_tipo_tabulador.TipoTabuladorRequestDos;
import rh.api.sistema.configuracion.nomina_motor_tipo_tabulador.TipoTabuladorService;
import rh.core.exception.ApiException;
import rh.core.persistence.model.*;
import rh.core.persistence.repository.*;

import java.io.InputStream;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class NominaMotorTabuladoresService {

    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private TipoTabuladorService tipoTabuladorService;
    @Autowired
    private MotorNominaClaveFederalRepository cveFedRepository;
    @Autowired
    private MotorNominaPuestoRepository puestoRepository;
    @Autowired
    private MotorNominaCategoryRepository categoryRepository;
    @Autowired
    private NominaMotorPerceptionRepository perceptionRepository;
    @Autowired
    private NominaMotorTabuladoresRepository tabuladoresRepository;
    @Autowired
    private NominaMotorTipoTabuladorRepository tipoTabuladorRepository;

    private String generarClaveUnica(String puestoConcat, Long tipoTabuladorId, Long percepcionId) {
        return (puestoConcat + "-" + tipoTabuladorId + "-" + percepcionId).toUpperCase();
    }

    private boolean isCategoriaVacia(String categoriaStr) {
        if (categoriaStr == null) {
            return true;
        }
        if (categoriaStr.trim().isEmpty()) {
            return true;
        }
        if (categoriaStr.equalsIgnoreCase("null")) {
            return true;
        }
        return false;
    }

    @Transactional
    public CargaTabuladorResponse procesarCargaMasiva(TipoTabuladorRequestDos request, MultipartFile fileConPlan,
            MultipartFile fileSinPlan, MultipartFile fileInterinos) {

        NominaMotorTipoTabuladorEntity tipoTabuladorEntidad = tipoTabuladorService.crearTipoTabulador(request);

        if ((fileConPlan == null || fileConPlan.isEmpty()) &&
                (fileSinPlan == null || fileSinPlan.isEmpty()) &&
                (fileInterinos == null || fileInterinos.isEmpty())) {
            log.info("No hay archivos para procesar. Solo se ha creado el tipo de tabulador.");
            CargaTabuladorResponse response = new CargaTabuladorResponse();
            response.setTotalProcesados(0);
            response.setTotalInsertados(0);
            response.setTotalOmitidos(0);
            response.setErrores(new ArrayList<>());
            return response;
        }

        Integer tabuladorNombreId = tipoTabuladorEntidad.getId();

        log.info("Precargando catálogos en memoria para carga masiva...");
        Map<String, MotorNominaClaveFederalCatEntity> cveFedMap = cveFedRepository.findAll().stream()
                .collect(Collectors.toMap(c -> c.getCvefed().toUpperCase(), c -> c, (a, b) -> a));
        Map<String, MotorNominaPuestoCatEntity> puestoMap = puestoRepository.findAll().stream()
                .collect(Collectors.toMap(c -> c.getName().toUpperCase(), c -> c, (a, b) -> a));
        Map<String, MotorNominaCategoriaCatEntity> categoriaMap = categoryRepository.findAll().stream()
                .collect(Collectors.toMap(c -> c.getName().toUpperCase(), c -> c, (a, b) -> a));
        Map<String, MotorNominaPercepcionEntity> percepcionMap = perceptionRepository.findAll().stream().collect(
                Collectors.toMap(c -> c.getCodigoEstatal().toUpperCase(), c -> c, (first, second) -> first));
        log.info("Catálogos cargados. Procesando archivos para inserción pura...");

        List<Object[]> lotesParaInsertar = new ArrayList<>();
        List<Map<String, Object>> errores = new ArrayList<>();
        int totalProcesados = 0;

        if (fileConPlan != null && !fileConPlan.isEmpty()) {
            totalProcesados += procesarArchivoParaInsercionPura(fileConPlan, 1, tabuladorNombreId, lotesParaInsertar,
                    errores, cveFedMap,
                    puestoMap, categoriaMap, percepcionMap);
        }
        if (fileSinPlan != null && !fileSinPlan.isEmpty()) {
            totalProcesados += procesarArchivoParaInsercionPura(fileSinPlan, 2, tabuladorNombreId, lotesParaInsertar,
                    errores, cveFedMap,
                    puestoMap, categoriaMap, percepcionMap);
        }
        if (fileInterinos != null && !fileInterinos.isEmpty()) {
            totalProcesados += procesarArchivoParaInsercionPura(fileInterinos, 3, tabuladorNombreId, lotesParaInsertar,
                    errores, cveFedMap,
                    puestoMap, categoriaMap, percepcionMap);
        }

        insertarTabuladores(lotesParaInsertar);

        CargaTabuladorResponse response = new CargaTabuladorResponse();
        response.setTotalProcesados(totalProcesados);
        response.setTotalInsertados(lotesParaInsertar.size());
        response.setTotalOmitidos(errores.size());
        response.setErrores(errores);

        return response;
    }

    private int procesarArchivoParaInsercionPura(MultipartFile file, int tipoTabuladorId, int tabuladorNombreId,
            List<Object[]> lotesParaInsertar, List<Map<String, Object>> errores,
            Map<String, MotorNominaClaveFederalCatEntity> cveFedMap, Map<String, MotorNominaPuestoCatEntity> puestoMap,
            Map<String, MotorNominaCategoriaCatEntity> categoriaMap,
            Map<String, MotorNominaPercepcionEntity> percepcionMap) {
        int filasProcesadas = 0;
        try (InputStream is = file.getInputStream()) {
            Workbook workbook = new XSSFWorkbook(is);
            Sheet sheet = workbook.getSheetAt(0);
            DataFormatter dataFormatter = new DataFormatter();
            Timestamp fechaDeCarga = Timestamp.valueOf(LocalDateTime.now());

            Row headerRow = sheet.getRow(0);
            Map<Integer, String> percepcionHeaders = new HashMap<>();
            for (int i = 3; i < headerRow.getLastCellNum() - 2; i++) {
                Cell cell = headerRow.getCell(i);
                if (cell != null) {
                    String headerValue = dataFormatter.formatCellValue(cell).trim();
                    if (!headerValue.isEmpty())
                        percepcionHeaders.put(i, headerValue);
                }
            }

            for (int i = 2; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null || row.getCell(0) == null || row.getCell(0).getCellType() == CellType.BLANK)
                    continue;

                String cveFedStr = getCellValueAsString(row.getCell(0), dataFormatter);
                String puestoStr = getCellValueAsString(row.getCell(1), dataFormatter);
                String categoriaStr = getCellValueAsString(row.getCell(2), dataFormatter);

                if (cveFedStr.isEmpty() && puestoStr.isEmpty())
                    continue;
                filasProcesadas++;

                String puestoConcat = cveFedStr + puestoStr + categoriaStr;

                for (Map.Entry<Integer, String> entry : percepcionHeaders.entrySet()) {
                    Cell ammountCell = row.getCell(entry.getKey());
                    if (ammountCell != null && ammountCell.getCellType() == CellType.NUMERIC
                            && ammountCell.getNumericCellValue() > 0) {
                        BigDecimal ammount = BigDecimal.valueOf(ammountCell.getNumericCellValue());
                        String percepcionCode = entry.getValue();

                        try {
                            MotorNominaPercepcionEntity percepcion = percepcionMap.get(percepcionCode.toUpperCase());
                            if (percepcion == null)
                                throw new RuntimeException("Percepción no encontrada: " + percepcionCode);

                            MotorNominaClaveFederalCatEntity cveFed = cveFedMap.get(cveFedStr.toUpperCase());
                            if (cveFed == null)
                                throw new RuntimeException("Clave Federal no encontrada: " + cveFedStr);

                            MotorNominaPuestoCatEntity puesto = puestoMap.get(puestoStr.toUpperCase());
                            if (puesto == null)
                                throw new RuntimeException("Puesto no encontrado: " + puestoStr);

                            MotorNominaCategoriaCatEntity categoria = categoriaMap.get(categoriaStr.toUpperCase());
                            if (categoria == null)
                                throw new RuntimeException("Categoría no encontrada: " + categoriaStr);

                            lotesParaInsertar.add(new Object[] {
                                    cveFed.getId(), puesto.getId(), categoria.getId(),
                                    percepcion.getId(), tipoTabuladorId, ammount,
                                    tabuladorNombreId, puestoConcat, fechaDeCarga
                            });

                        } catch (Exception e) {
                            errores.add(Map.of("fila", i + 1, "archivo", file.getOriginalFilename(), "dato",
                                    percepcionCode, "error", e.getMessage()));
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("Error fatal al procesar el archivo {}: {}", file.getOriginalFilename(), e.getMessage());
            errores.add(Map.of("archivo", file.getOriginalFilename(), "error", "Formato de archivo inválido."));
        }
        return filasProcesadas;
    }

    @Transactional
    public CargaTabuladorResponse procesarEdicionMasiva(TipoTabuladorRequestDos request, MultipartFile fileConPlan,
            MultipartFile fileSinPlan, MultipartFile fileInterinos) {
        if (request.getId() == null) {
            throw new IllegalArgumentException("El ID del tipo de tabulador es obligatorio para la edición.");
        }

        NominaMotorTipoTabuladorEntity tipoTabuladorEntidad = tipoTabuladorService
                .actualizarTipoTabulador(request.getId(), request);

        if ((fileConPlan == null || fileConPlan.isEmpty()) &&
                (fileSinPlan == null || fileSinPlan.isEmpty()) &&
                (fileInterinos == null || fileInterinos.isEmpty())) {
            log.info("No hay archivos para procesar. Solo se ha actualizado el tipo de tabulador.");
            CargaTabuladorResponse response = new CargaTabuladorResponse();
            response.setTotalProcesados(0);
            response.setTotalInsertados(0);
            response.setTotalActualizados(0);
            response.setTotalOmitidos(0);
            response.setErrores(new ArrayList<>());
            return response;
        }

        Integer tabuladorNombreId = tipoTabuladorEntidad.getId();

        log.info("Precargando catálogos y tabuladores existentes para el ID de tabulador: {}", tabuladorNombreId);
        Map<String, MotorNominaClaveFederalCatEntity> cveFedMap = cveFedRepository.findAll().stream()
                .collect(Collectors.toMap(c -> c.getCvefed().toUpperCase(), c -> c, (a, b) -> a));
        Map<String, MotorNominaPuestoCatEntity> puestoMap = puestoRepository.findAll().stream()
                .collect(Collectors.toMap(c -> c.getName().toUpperCase(), c -> c, (a, b) -> a));
        Map<String, MotorNominaCategoriaCatEntity> categoriaMap = categoryRepository.findAll().stream()
                .collect(Collectors.toMap(c -> c.getName().toUpperCase(), c -> c, (a, b) -> a));
        Map<String, MotorNominaPercepcionEntity> percepcionMap = perceptionRepository.findAll().stream()
                .collect(Collectors.toMap(c -> c.getCodigoEstatal().toUpperCase(), c -> c, (f, s) -> f));

        Map<TabuladorPK, NominaMotorTabuladoresEntity> existentesMap = tabuladoresRepository
                .findAllByTabuladorNombreId(tabuladorNombreId).stream()
                .collect(Collectors.toMap(
                        NominaMotorTabuladoresEntity::getPk,
                        t -> t,
                        (first, second) -> first));
        log.info("Carga en memoria completada. Se encontraron {} registros existentes.", existentesMap.size());

        List<Object[]> lotesParaInsertar = new ArrayList<>();
        List<Object[]> lotesParaActualizar = new ArrayList<>();
        List<Map<String, Object>> errores = new ArrayList<>();
        int totalProcesados = 0;

        if (fileConPlan != null && !fileConPlan.isEmpty()) {
            totalProcesados += procesarArchivoParaEdicion(fileConPlan, 1L, tabuladorNombreId, lotesParaInsertar,
                    lotesParaActualizar, errores, existentesMap, cveFedMap, puestoMap, categoriaMap, percepcionMap);
        }
        if (fileSinPlan != null && !fileSinPlan.isEmpty()) {
            totalProcesados += procesarArchivoParaEdicion(fileSinPlan, 2L, tabuladorNombreId, lotesParaInsertar,
                    lotesParaActualizar, errores, existentesMap, cveFedMap, puestoMap, categoriaMap, percepcionMap);
        }
        if (fileInterinos != null && !fileInterinos.isEmpty()) {
            totalProcesados += procesarArchivoParaEdicion(fileInterinos, 3L, tabuladorNombreId, lotesParaInsertar,
                    lotesParaActualizar, errores, existentesMap, cveFedMap, puestoMap, categoriaMap, percepcionMap);
        }

        actualizarTabuladores(lotesParaActualizar);
        insertarTabuladores(lotesParaInsertar);

        CargaTabuladorResponse response = new CargaTabuladorResponse();
        response.setTotalProcesados(totalProcesados);
        response.setTotalInsertados(lotesParaInsertar.size());
        response.setTotalActualizados(lotesParaActualizar.size());
        response.setTotalOmitidos(totalProcesados - lotesParaInsertar.size() - lotesParaActualizar.size());
        response.setErrores(errores);
        return response;
    }

    private int procesarArchivoParaEdicion(MultipartFile file, Long tipoTabuladorId, int tabuladorNombreId,
            List<Object[]> lotesParaInsertar, List<Object[]> lotesParaActualizar,
            List<Map<String, Object>> errores, Map<TabuladorPK, NominaMotorTabuladoresEntity> existentesMap,
            Map<String, MotorNominaClaveFederalCatEntity> cveFedMap, Map<String, MotorNominaPuestoCatEntity> puestoMap,
            Map<String, MotorNominaCategoriaCatEntity> categoriaMap,
            Map<String, MotorNominaPercepcionEntity> percepcionMap) {

        int filasProcesadas = 0;
        log.info("--- Iniciando procesamiento de edición para el archivo: {} ---", file.getOriginalFilename());

        try (InputStream is = file.getInputStream()) {
            Workbook workbook = new XSSFWorkbook(is);
            Sheet sheet = workbook.getSheetAt(0);
            DataFormatter dataFormatter = new DataFormatter();
            Timestamp fechaDeCarga = Timestamp.valueOf(LocalDateTime.now());

            Row headerRow = sheet.getRow(0);
            Map<Integer, String> percepcionHeaders = new HashMap<>();
            for (int i = 3; i < headerRow.getLastCellNum() - 1; i++) {
                Cell cell = headerRow.getCell(i);
                if (cell != null) {
                    String headerValue = dataFormatter.formatCellValue(cell).trim();
                    if (!headerValue.isEmpty())
                        percepcionHeaders.put(i, headerValue);
                }
            }

            for (int i = 2; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null || row.getCell(0) == null || row.getCell(0).getCellType() == CellType.BLANK)
                    continue;

                String cveFedStr = getCellValueAsString(row.getCell(0), dataFormatter);
                String puestoStr = getCellValueAsString(row.getCell(1), dataFormatter);
                String categoriaStr = getCellValueAsString(row.getCell(2), dataFormatter);

                if (cveFedStr.isEmpty() && puestoStr.isEmpty())
                    continue;

                filasProcesadas++;
                log.info("[Fila {}] Procesando: ClaveFederal='{}', Puesto='{}', Categoria='{}'", i + 1, cveFedStr,
                        puestoStr, categoriaStr);

                MotorNominaClaveFederalCatEntity cveFed = cveFedMap.get(cveFedStr);
                if (cveFed == null) {
                    String errorMsg = String.format("La Clave Federal '%s' no fue encontrada en el catálogo.",
                            cveFedStr);
                    log.warn("[Fila {}] OMITIDA. Causa: {}", i + 1, errorMsg);
                    errores.add(Map.of("fila", i + 1, "archivo", file.getOriginalFilename(), "dato", cveFedStr, "error",
                            errorMsg));
                    continue;
                }

                MotorNominaPuestoCatEntity puesto = puestoMap.get(puestoStr.toUpperCase());
                if (puesto == null) {
                    String errorMsg = String.format("El Puesto '%s' no fue encontrado en el catálogo.", puestoStr);
                    log.warn("[Fila {}] OMITIDA. Causa: {}", i + 1, errorMsg);
                    errores.add(Map.of("fila", i + 1, "archivo", file.getOriginalFilename(), "dato", puestoStr, "error",
                            errorMsg));
                    continue;
                }

                MotorNominaCategoriaCatEntity categoria;
                if (isCategoriaVacia(categoriaStr)) {
                    categoria = new MotorNominaCategoriaCatEntity();
                    categoria.setId(748L);
                    log.info("[Fila {}] Categoría vacía, se asigna ID 748 por defecto.", i + 1);
                } else {
                    categoria = categoriaMap.get(categoriaStr.toUpperCase());
                    if (categoria == null) {
                        String errorMsg = String.format("La Categoría '%s' no fue encontrada en el catálogo.",
                                categoriaStr);
                        log.info("[Fila {}] OMITIDA. Causa: {}", i + 1, errorMsg);
                        errores.add(Map.of("fila", i + 1, "archivo", file.getOriginalFilename(), "dato", categoriaStr,
                                "error", errorMsg));
                        continue;
                    }
                }

                for (Map.Entry<Integer, String> entry : percepcionHeaders.entrySet()) {
                    Cell ammountCell = row.getCell(entry.getKey());
                    if (ammountCell != null && ammountCell.getCellType() == CellType.NUMERIC
                            && ammountCell.getNumericCellValue() > 0) {
                        BigDecimal ammount = BigDecimal.valueOf(ammountCell.getNumericCellValue());
                        String percepcionCode = entry.getValue();

                        MotorNominaPercepcionEntity percepcion = percepcionMap.get(percepcionCode.toUpperCase());
                        if (percepcion == null) {
                            String errorMsg = "La Percepción '" + percepcionCode
                                    + "' no fue encontrada en el catálogo.";
                            log.info("[Fila {}] ERROR. Causa: {}", i + 1, errorMsg);
                            errores.add(Map.of("fila", i + 1, "archivo", file.getOriginalFilename(), "dato",
                                    percepcionCode, "error", errorMsg));
                            continue;
                        }

                        TabuladorPK pk = new TabuladorPK();
                        pk.setCveFedId(cveFed.getId());
                        pk.setPuestoId(puesto.getId());
                        pk.setCategoriaId(categoria.getId());
                        pk.setPercepcionId(percepcion.getId());
                        pk.setTipoTabuladorId(tipoTabuladorId);

                        NominaMotorTabuladoresEntity tabuladorExistente = existentesMap.get(pk);
                        if (tabuladorExistente != null) {
                            if (tabuladorExistente.getAmmount().compareTo(ammount) != 0) {
                                log.info(
                                        "[Fila {}] ACCIÓN: ACTUALIZAR. Percepción: {}, Monto anterior: {}, Monto nuevo: {}",
                                        i + 1, percepcionCode, tabuladorExistente.getAmmount(), ammount);
                                lotesParaActualizar.add(new Object[] { ammount, tabuladorExistente.getId() });
                            } else {
                                log.info("Si mi loco, es eso");
                            }
                        } else {
                            log.info("[Fila {}] ACCIÓN: INSERTAR. Percepción: {}, Monto: {}", i + 1, percepcionCode,
                                    ammount);
                            String puestoConcat = cveFed.getCvefed() + puesto.getName()
                                    + (categoria.getName() != null ? categoria.getName() : "");
                            lotesParaInsertar.add(new Object[] {
                                    cveFed.getId(), puesto.getId(), categoria.getId(),
                                    percepcion.getId(), tipoTabuladorId.intValue(), ammount,
                                    tabuladorNombreId, puestoConcat, fechaDeCarga
                            });
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("Error fatal al procesar el archivo {}: {}", file.getOriginalFilename(), e.getMessage(), e);
            errores.add(Map.of("archivo", file.getOriginalFilename(), "error", "Formato de archivo inválido."));
        }
        log.info("--- Procesamiento de edición finalizado para: {} ---", file.getOriginalFilename());
        return filasProcesadas;
    }

    private void insertarTabuladores(List<Object[]> lotes) {
        if (lotes.isEmpty())
            return;

        log.info("Insertando {} nuevos registros en lote...", lotes.size());
        String sql = "INSERT INTO nomina_motor_tabuladores (cve_fed_id, puesto_id, categoria_id, percepcion_id, tipo_tabulador_id, ammount, tabulador_nombre_id, puesto_concat, fecha_carga) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps, int i) throws SQLException {
                Object[] values = lotes.get(i);
                ps.setLong(1, (Long) values[0]);
                ps.setLong(2, (Long) values[1]);
                ps.setLong(3, (Long) values[2]);
                ps.setLong(4, (Long) values[3]);
                ps.setInt(5, (Integer) values[4]);
                ps.setBigDecimal(6, (BigDecimal) values[5]);
                ps.setInt(7, (Integer) values[6]);
                ps.setString(8, (String) values[7]);
                ps.setTimestamp(9, (Timestamp) values[8]);
            }

            @Override
            public int getBatchSize() {
                return lotes.size();
            }
        });
        log.info("Inserción en lote finalizada.");
    }

    private void actualizarTabuladores(List<Object[]> lotes) {
        if (lotes.isEmpty())
            return;

        log.info("Actualizando {} registros existentes en lote...", lotes.size());
        String sql = "UPDATE nomina_motor_tabuladores SET ammount = ? WHERE id = ?";

        jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps, int i) throws SQLException {
                Object[] values = lotes.get(i);
                ps.setBigDecimal(1, (BigDecimal) values[0]);
                ps.setInt(2, (Integer) values[1]);
            }

            @Override
            public int getBatchSize() {
                return lotes.size();
            }
        });
        log.info("Actualización en lote finalizada.");
    }

    private String getCellValueAsString(Cell cell, DataFormatter dataFormatter) {
        return (cell == null) ? "" : dataFormatter.formatCellValue(cell).trim();
    }

    public Page<NominaMotorTabuladoresEntity> getTabuladores(Integer tabuladorNombreId, Long cveFedId,
            Long puestoId, Long categoriaId, Integer tipoTabulador, Pageable pageable) {
        Specification<NominaMotorTabuladoresEntity> spec = NominaMotorTabuladoresSpecification
                .findByCriteria(tabuladorNombreId, cveFedId, puestoId, categoriaId, tipoTabulador);
        return tabuladoresRepository.findAll(spec, pageable);
    }

    public NominaMotorTabuladoresEntity getTabuladorById(Long id) {
        return tabuladoresRepository.findById(id)
                .orElseThrow(() -> new ApiException("No se encontró el tabulador con el id: " + id));
    }

    public List<NominaMotorTabuladoresEntity> getSueldoTabuladorInterinos( Long cveId, Long puestoId, Long categoriaId) {
        List<NominaMotorTabuladoresEntity> results = tabuladoresRepository.getSueldoTabuladorInterinos(
            cveId, puestoId, categoriaId);

        return results;

    }

    public List<NominaMotorTabuladoresEntity> findByTipoTabuladorIdAndCveFedAndPuestoAndCategoriaAndPercepcionId(String cveFed,
                                                                                                           String puesto,
                                                                                                           String categoria)
    {

        return tabuladoresRepository.findByTipoTabuladorIdAndCveFedAndPuestoAndCategoriaAndPercepcionId( cveFed, puesto, categoria);

    }

    @Transactional(readOnly = true)
    public List<NominaMotorTabuladoresEntity> findTabuladorActualByParams(Long cveId, Long puestoId, Long categoriaId,
            Long percepcionId) {
        List<NominaMotorTabuladoresEntity> results = tabuladoresRepository.findTabuladorActualByParams(
                cveId, puestoId, categoriaId, percepcionId);

        if (results.isEmpty()) {
            throw new ApiException(
                    String.format(
                            "No se encontró un tabulador actual con los parámetros: cveId=%d, puestoId=%d, categoriaId=%d, percepcionId=%d",
                            cveId, puestoId, categoriaId, percepcionId));
        }

        return results;
    }

    @Transactional
    public NominaMotorTabuladoresEntity createTabulador(TabuladorCreateDTO dto) {
        MotorNominaClaveFederalCatEntity cveFed = cveFedRepository.findById(dto.getCveFedId())
                .orElseThrow(() -> new ApiException("Clave federal no encontrada."));
        MotorNominaPuestoCatEntity puesto = puestoRepository.findById(dto.getPuestoId())
                .orElseThrow(() -> new ApiException("Puesto no encontrado."));
        MotorNominaCategoriaCatEntity categoria = categoryRepository.findById(dto.getCategoriaId())
                .orElseThrow(() -> new ApiException("Categoría no encontrada."));
        MotorNominaPercepcionEntity percepcion = perceptionRepository.findById(dto.getPercepcionId())
                .orElseThrow(() -> new ApiException("Percepción no encontrada."));
        NominaMotorTipoTabuladorEntity tipoTabulador = tipoTabuladorRepository.findById(dto.getTabuladorNombreId())
                .orElseThrow(() -> new ApiException("El ID del nombre del tabulador no fue encontrado."));

        TabuladorPK tabuladorPK = new TabuladorPK();

        tabuladorPK.setCveFedId(dto.getCveFedId());
        tabuladorPK.setPuestoId(dto.getPuestoId());
        tabuladorPK.setCategoriaId(dto.getCategoriaId());
        tabuladorPK.setPercepcionId(dto.getPercepcionId());
        tabuladorPK.setTipoTabuladorId(dto.getTipoTabuladorId());

        NominaMotorTabuladoresEntity nuevoTabulador = new NominaMotorTabuladoresEntity();
        nuevoTabulador.setPk(tabuladorPK);

        nuevoTabulador.setCveFed(cveFed);
        nuevoTabulador.setPuesto(puesto);
        nuevoTabulador.setCategoria(categoria);
        nuevoTabulador.setPercepcion(percepcion);
        nuevoTabulador.setTabuladorNombre(tipoTabulador);
        nuevoTabulador.setAmmount(dto.getAmmount());
        nuevoTabulador.setPuestoConcat(cveFed.getCvefed() + puesto.getName() + categoria.getName());
        nuevoTabulador.setFechaCarga(LocalDateTime.now());

        return tabuladoresRepository.save(nuevoTabulador);
    }

    @Transactional
    public NominaMotorTabuladoresEntity updateTabulador(Long id, TabuladorUpdateDTO dto) {
        NominaMotorTabuladoresEntity tabulador = getTabuladorById(id);

        MotorNominaClaveFederalCatEntity cveFed = cveFedRepository.findById(dto.getCveFedId())
                .orElseThrow(() -> new ApiException("Clave federal no encontrada."));
        MotorNominaPuestoCatEntity puesto = puestoRepository.findById(dto.getPuestoId())
                .orElseThrow(() -> new ApiException("Puesto no encontrado."));
        MotorNominaCategoriaCatEntity categoria = categoryRepository.findById(dto.getCategoriaId())
                .orElseThrow(() -> new ApiException("Categoría no encontrada."));
        MotorNominaPercepcionEntity percepcion = perceptionRepository.findById(dto.getPercepcionId())
                .orElseThrow(() -> new ApiException("Percepción no encontrada."));

        tabulador.setCveFed(cveFed);
        tabulador.setPuesto(puesto);
        tabulador.setCategoria(categoria);
        tabulador.setPercepcion(percepcion);
        tabulador.getPk().setTipoTabuladorId(dto.getTipoTabuladorId());
        tabulador.setAmmount(dto.getAmmount());
        tabulador.setPuestoConcat(cveFed.getCvefed() + puesto.getName() + categoria.getName());

        return tabuladoresRepository.save(tabulador);
    }

    @Transactional
    public void deleteTabulador(Long id) {
        if (!tabuladoresRepository.existsById(id)) {
            throw new ApiException("No se encontró el tabulador con el id: " + id);
        }
        tabuladoresRepository.deleteById(id);
    }

    public TabuladorVistaDTO getTabuladorParaVista(Integer tabuladorNombreId, Long cveFedId, Long puestoId,
            Long categoriaId, Integer tipoTabulador) {
        log.info("Generando vista de tabla para el tabulador ID: {}", tabuladorNombreId);

        Specification<NominaMotorTabuladoresEntity> spec = NominaMotorTabuladoresSpecification
                .findByCriteria(tabuladorNombreId, cveFedId, puestoId, categoriaId, tipoTabulador);
        List<NominaMotorTabuladoresEntity> tabuladores = tabuladoresRepository.findAll(spec);

        if (tabuladores.isEmpty()) {
            TabuladorVistaDTO dtoVacio = new TabuladorVistaDTO();
            dtoVacio.setHeaders(Collections.emptyList());
            dtoVacio.setFilas(Collections.emptyList());
            return dtoVacio;
        }

        Map<String, TabuladorFilaDTO> filasMap = new LinkedHashMap<>();
        Set<String> percepcionHeaders = new LinkedHashSet<>();

        for (NominaMotorTabuladoresEntity entity : tabuladores) {
            String claveFila = entity.getCveFed().getCvefed() + "-" + entity.getPuesto().getName() + "-"
                    + entity.getCategoria().getName() + "-" + entity.getPk().getTipoTabuladorId();

            TabuladorFilaDTO fila = filasMap.computeIfAbsent(claveFila, k -> {
                TabuladorFilaDTO nuevaFila = new TabuladorFilaDTO();
                nuevaFila.setCveFed(entity.getCveFed().getCvefed());
                nuevaFila.setPuesto(entity.getPuesto().getName());
                nuevaFila.setCategoria(entity.getCategoria().getName());

                Long tipoId = entity.getPk().getTipoTabuladorId();
                nuevaFila.setTipoTabuladorId(tipoId);
                switch (tipoId.intValue()) {
                    case 1:
                        nuevaFila.setTipoTabuladorNombre("CON PLAN");
                        break;
                    case 2:
                        nuevaFila.setTipoTabuladorNombre("SIN PLAN");
                        break;
                    case 3:
                        nuevaFila.setTipoTabuladorNombre("INTERINOS");
                        break;
                    default:
                        nuevaFila.setTipoTabuladorNombre("DESCONOCIDO");
                        break;
                }
                return nuevaFila;
            });

            String codigoPercepcion = entity.getPercepcion().getCodigoEstatal();
            fila.getPercepciones().put(codigoPercepcion, entity.getAmmount());

            percepcionHeaders.add(codigoPercepcion);
        }

        TabuladorVistaDTO resultado = new TabuladorVistaDTO();
        resultado.setHeaders(new ArrayList<>(percepcionHeaders));
        resultado.setFilas(new ArrayList<>(filasMap.values()));

        return resultado;
    }
}