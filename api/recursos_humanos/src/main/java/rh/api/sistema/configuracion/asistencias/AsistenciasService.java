package rh.api.sistema.configuracion.asistencias;

import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.web.multipart.MultipartFile;
import rh.api.sistema.configuracion.asistencias.DTOs.AltaInansistenciaDTO;
import rh.api.sistema.configuracion.asistencias.DTOs.DiasFestivoRequest;
import rh.api.sistema.configuracion.asistencias.DTOs.RespuestaCargaAsistencias;
import rh.api.sistema.configuracion.constantes.Conceptos;
import rh.api.sistema.configuracion.constantes.TipoMovimientoRevisionNomina;
import rh.api.sistema.configuracion.movimientosrevisionnomina.MovimientosRevisionNominaService;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoTabulador;
import rh.api.sistema.configuracion.nomina_motor_empleado_oficio.NominaMotorEmpleadoOficioService;
import rh.api.sistema.configuracion.nomina_motor_empleado_oficio.dto.NominaMotorEmpleadoOficioPensionAlimenticiaDTO;
import rh.api.sistema.configuracion.utils.Utilities;
import rh.core.persistence.model.*;

import rh.core.persistence.repository.*;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Service
@Slf4j
public class AsistenciasService {

    @Autowired
    private DiasFestivosRepository diasFestivosRepository;
    @Autowired
    private TipoAsistenciaRepository tipoAsistenciaRepository;
    @Autowired
    private TipoRegistroRepository tipoRegistroRepository;
    @Autowired
    private RegistroAsistenciaRepository registroAsistenciaRepository;
    @Autowired
    private EmpleadoRepository empleadoRepository;

    @Autowired
    private NominaMotorEmpleadoOficioService altaIncidenciasService;

    @Autowired
    private NominaMotorEmpleadoPlazaRepository nominaMotorEmpleadoPlazaRepository;

    @Autowired
    private NominaMotorPlazaRepository nominaMotorPlazaRepository;

    @Autowired
    private NominaMotorTabuladoresRepository tabuladoresRepository;

    @Autowired
    private NominaMotorTipoTabuladorRepository tipoTabuladorRepository;

    @Autowired
    private MovimientosRevisionNominaService movimientosRevisionNominaService;

    @Autowired
    @Lazy
    private AsistenciasService self;

    private final ConcurrentMap<String, Boolean> enProceso = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, RespuestaCargaAsistencias> resultados = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, Boolean> enProcesoFestivos = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, Map<String, Object>> resultadosFestivos = new ConcurrentHashMap<>();

    @Transactional
    public ResponseEntity<?> crearDiaFestivo(DiasFestivoRequest request) {
        try {
            if ( request.getNombre() == null || request.getNombre().isBlank() || request.getFecha() == null ) {
                return ResponseEntity.badRequest().body(Map.of("mensaje", "nombre, fecha y periodo son obligatorios."));
            }
            String nom = request.getNombre().trim();

            DiasFestivosEntity ent = new DiasFestivosEntity();
            ent.setNombre(nom);
            ent.setFecha(request.getFecha());
            ent.setFechaFin(request.getFechaFin());
            ent.setPeriodo(request.getPeriodo());
            ent.setColor(request.getColor());
            ent = diasFestivosRepository.save(ent);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of("mensaje", "Día festivo creado correctamente.", "diaFestivo", ent));

        } catch (Exception e) {
            log.error("Error al crear día festivo: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("mensaje", "Error al crear el día festivo."));
        }
    }

    @Transactional
    public ResponseEntity<?> actualizarDiaFestivo(Integer id, DiasFestivoRequest request) {
        try {
            if (request.getNombre() == null || request.getNombre().isBlank() || request.getFecha() == null) {
                return ResponseEntity.badRequest().body(Map.of("mensaje", "nombre, fecha  son obligatorios."));
            }
            String nom = request.getNombre().trim();

            DiasFestivosEntity ent = diasFestivosRepository.findById(id).orElse(null);
            if (ent == null)
                return ResponseEntity.noContent().build();

            var duplicado = diasFestivosRepository.findByNombreIgnoreCase(nom)
                    .filter(e -> !e.getId().equals(id));
            if (duplicado.isPresent()) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(Map.of("mensaje", "Ya existe un día festivo con ese nombre."));
            }

            ent.setNombre(nom);
            ent.setFecha(request.getFecha());
            ent.setFechaFin(request.getFechaFin());
            ent.setPeriodo(request.getPeriodo());
            ent.setColor(request.getColor());
            diasFestivosRepository.save(ent);

            return ResponseEntity.ok(Map.of("mensaje", "Día festivo actualizado correctamente.", "diaFestivo", ent));

        } catch (Exception e) {
            log.error("Error al actualizar día festivo id={}: {}", id, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("mensaje", "Error al actualizar el día festivo."));
        }
    }

    public ResponseEntity<?> listarDiasFestivos(LocalDate desde, LocalDate hasta) {
        if (desde != null && hasta != null && hasta.isBefore(desde)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("mensaje", "'hasta' no puede ser anterior a 'desde'"));
        }

        java.util.Date desdeDate = (desde != null) ? java.sql.Date.valueOf(desde) : null;
        java.util.Date hastaDate = (hasta != null) ? java.sql.Date.valueOf(hasta) : null;

        List<DiasFestivosEntity> lista = diasFestivosRepository.buscarPorRango(desdeDate, hastaDate);
        return ResponseEntity.ok(lista);
    }


    @Transactional(readOnly = true)
    public ResponseEntity<?> obtenerDiaFestivoPorId(Integer id) {
        try {
            return diasFestivosRepository.findById(id)
                    .<ResponseEntity<?>>map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.noContent().build());
        } catch (Exception e) {
            log.error("Error al obtener día festivo id={}: {}", id, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("mensaje", "Error al obtener el día festivo."));
        }
    }

    @Transactional
    public ResponseEntity<?> eliminarDiaFestivo(Integer id) {
        try {
            log.info("[DELETE dias_festivos] id={}", id);
            var opt = diasFestivosRepository.findById(id);
            if (opt.isEmpty())
                return ResponseEntity.noContent().build();
            diasFestivosRepository.delete(opt.get());
            return ResponseEntity.ok(Map.of("mensaje", "Día festivo eliminado correctamente.", "idEliminado", id));
        } catch (DataIntegrityViolationException dive) {
            return ResponseEntity.status(409).body(Map.of(
                    "mensaje", "No se puede eliminar: está en uso por otros registros.",
                    "detalle", "Violación de integridad referencial (FK)"));
        } catch (Exception e) {
            log.error("Error al eliminar día festivo id={}: {}", id, e.getMessage(), e);
            return ResponseEntity.status(500).body(Map.of("mensaje", "Error al eliminar el día festivo."));
        }
    }

    @Transactional
    public ResponseEntity<?> crearTipoAsistencia(String nombre) {
        try {
            if (nombre == null || nombre.isBlank()) {
                return ResponseEntity.badRequest().body(Map.of("mensaje", "El nombre es obligatorio."));
            }
            String nom = nombre.trim();

            if (tipoAsistenciaRepository.existsByNombreIgnoreCase(nom)) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(Map.of("mensaje", "Ya existe un tipo de asistencia con ese nombre."));
            }

            TipoAsistenciaEntity ent = new TipoAsistenciaEntity();
            ent.setNombre(nom);
            ent = tipoAsistenciaRepository.save(ent);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of("mensaje", "Tipo de asistencia creado correctamente.", "tipoAsistencia", ent));

        } catch (Exception e) {
            log.error("Error al crear tipo de asistencia: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("mensaje", "Error al crear el tipo de asistencia."));
        }
    }

    @Transactional(readOnly = true)
    public ResponseEntity<?> listarTiposAsistencia() {
        try {
            List<TipoAsistenciaEntity> lista = tipoAsistenciaRepository.findAll(Sort.by(Sort.Direction.ASC, "id"));
            if (lista.isEmpty())
                return ResponseEntity.noContent().build();
            return ResponseEntity.ok(lista);
        } catch (Exception e) {
            log.error("Error al listar tipos de asistencia: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("mensaje", "Error al listar tipos de asistencia."));
        }
    }

    @Transactional(readOnly = true)
    public ResponseEntity<?> obtenerTipoAsistenciaPorId(Integer id) {
        try {
            return tipoAsistenciaRepository.findById(id)
                    .<ResponseEntity<?>>map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.noContent().build());
        } catch (Exception e) {
            log.error("Error al obtener tipo de asistencia id={}: {}", id, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("mensaje", "Error al obtener el tipo de asistencia."));
        }
    }

    @Transactional
    public ResponseEntity<?> actualizarTipoAsistencia(Integer id, String nombre) {
        try {
            if (nombre == null || nombre.isBlank()) {
                return ResponseEntity.badRequest().body(Map.of("mensaje", "El nombre es obligatorio."));
            }
            String nom = nombre.trim();

            TipoAsistenciaEntity ent = tipoAsistenciaRepository.findById(id).orElse(null);
            if (ent == null)
                return ResponseEntity.noContent().build();

            var duplicado = tipoAsistenciaRepository.findByNombreIgnoreCase(nom)
                    .filter(e -> !e.getId().equals(id));
            if (duplicado.isPresent()) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(Map.of("mensaje", "Ya existe un tipo de asistencia con ese nombre."));
            }

            ent.setNombre(nom);
            tipoAsistenciaRepository.save(ent);

            return ResponseEntity
                    .ok(Map.of("mensaje", "Tipo de asistencia actualizado correctamente.", "tipoAsistencia", ent));

        } catch (Exception e) {
            log.error("Error al actualizar tipo de asistencia id={}: {}", id, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("mensaje", "Error al actualizar el tipo de asistencia."));
        }
    }

    @Transactional
    public ResponseEntity<?> eliminarTipoAsistencia(Integer id) {
        try {
            log.info("[DELETE tipo_asistencia] id={}", id);
            var opt = tipoAsistenciaRepository.findById(id);
            if (opt.isEmpty())
                return ResponseEntity.noContent().build();
            tipoAsistenciaRepository.delete(opt.get());
            return ResponseEntity
                    .ok(Map.of("mensaje", "Tipo de asistencia eliminado correctamente.", "idEliminado", id));
        } catch (DataIntegrityViolationException dive) {
            return ResponseEntity.status(409).body(Map.of(
                    "mensaje", "No se puede eliminar: está en uso por otros registros.",
                    "detalle", "Violación de integridad referencial (FK)"));
        } catch (Exception e) {
            log.error("Error al eliminar tipo de asistencia id={}: {}", id, e.getMessage(), e);
            return ResponseEntity.status(500).body(Map.of("mensaje", "Error al eliminar el tipo de asistencia."));
        }
    }

    @Transactional
    public ResponseEntity<?> crearTipoRegistro(String nombre) {
        try {
            if (nombre == null || nombre.isBlank()) {
                return ResponseEntity.badRequest().body(Map.of("mensaje", "El nombre es obligatorio."));
            }
            String nom = nombre.trim();

            if (tipoRegistroRepository.existsByNombreIgnoreCase(nom)) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(Map.of("mensaje", "Ya existe un tipo de registro con ese nombre."));
            }

            TipoRegistroEntity ent = new TipoRegistroEntity();
            ent.setNombre(nom);
            ent = tipoRegistroRepository.save(ent);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of("mensaje", "Tipo de registro creado correctamente.", "tipoRegistro", ent));

        } catch (Exception e) {
            log.error("Error al crear tipo de registro: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("mensaje", "Error al crear el tipo de registro."));
        }
    }

    @Transactional(readOnly = true)
    public ResponseEntity<?> listarTiposRegistro() {
        try {
            List<TipoRegistroEntity> lista = tipoRegistroRepository.findAll(Sort.by(Sort.Direction.ASC, "id"));
            if (lista.isEmpty())
                return ResponseEntity.noContent().build();
            return ResponseEntity.ok(lista);
        } catch (Exception e) {
            log.error("Error al listar tipos de registro: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("mensaje", "Error al listar tipos de registro."));
        }
    }

    @Transactional(readOnly = true)
    public ResponseEntity<?> obtenerTipoRegistroPorId(Integer id) {
        try {
            return tipoRegistroRepository.findById(id)
                    .<ResponseEntity<?>>map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.noContent().build());
        } catch (Exception e) {
            log.error("Error al obtener tipo de registro id={}: {}", id, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("mensaje", "Error al obtener el tipo de registro."));
        }
    }

    @Transactional
    public ResponseEntity<?> actualizarTipoRegistro(Integer id, String nombre) {
        try {
            if (nombre == null || nombre.isBlank()) {
                return ResponseEntity.badRequest().body(Map.of("mensaje", "El nombre es obligatorio."));
            }
            String nom = nombre.trim();

            TipoRegistroEntity ent = tipoRegistroRepository.findById(id).orElse(null);
            if (ent == null)
                return ResponseEntity.noContent().build();

            var duplicado = tipoRegistroRepository.findByNombreIgnoreCase(nom)
                    .filter(e -> !e.getId().equals(id));
            if (duplicado.isPresent()) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(Map.of("mensaje", "Ya existe un tipo de registro con ese nombre."));
            }

            ent.setNombre(nom);
            tipoRegistroRepository.save(ent);

            return ResponseEntity
                    .ok(Map.of("mensaje", "Tipo de registro actualizado correctamente.", "tipoRegistro", ent));

        } catch (Exception e) {
            log.error("Error al actualizar tipo de registro id={}: {}", id, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("mensaje", "Error al actualizar el tipo de registro."));
        }
    }

    @Transactional
    public ResponseEntity<?> eliminarTipoRegistro(Integer id) {
        try {
            log.info("[DELETE tipo_registro] id={}", id);
            var opt = tipoRegistroRepository.findById(id);
            if (opt.isEmpty())
                return ResponseEntity.noContent().build();
            tipoRegistroRepository.delete(opt.get());
            return ResponseEntity.ok(Map.of("mensaje", "Tipo de registro eliminado correctamente.", "idEliminado", id));
        } catch (DataIntegrityViolationException dive) {
            return ResponseEntity.status(409).body(Map.of(
                    "mensaje", "No se puede eliminar: está en uso por otros registros.",
                    "detalle", "Violación de integridad referencial (FK)"));
        } catch (Exception e) {
            log.error("Error al eliminar tipo de registro id={}: {}", id, e.getMessage(), e);
            return ResponseEntity.status(500).body(Map.of("mensaje", "Error al eliminar el tipo de registro."));
        }
    }

    @Transactional
    public ResponseEntity<?> crearRegistroAsistencia(
            Integer idEmpleado,
            String numeroEmpleado,
            LocalDate fechaInicio,
            LocalDate fechaFin,
            LocalTime horaInicio,
            LocalTime horaFin,
            Integer tipoAsistenciaId,
            String tipoRegistro,
            String motivo,
            String descripcion) {
        try {
            if (idEmpleado == null || fechaInicio == null || fechaFin == null || horaInicio == null || horaFin == null
                    || tipoAsistenciaId == null || tipoRegistro == null) {
                return ResponseEntity.badRequest().body(Map.of(
                        "mensaje",
                        "idEmpleado, fechaInicio, fechaFin, horaInicio, horaFin, tipoAsistenciaId y tipoRegistro son obligatorios."));
            }

            if (fechaFin.isBefore(fechaInicio) || (fechaFin.isEqual(fechaInicio) && horaFin.isBefore(horaInicio))) {
                return ResponseEntity.badRequest().body(Map.of(
                        "mensaje", "La fecha/hora de fin no puede ser anterior a la fecha/hora de inicio."));
            }

            EmpleadoEntity emp = empleadoRepository.findById(idEmpleado).orElse(null);
            if (emp == null) {
                return ResponseEntity.badRequest().body(Map.of("mensaje", "El empleado especificado no existe."));
            }
            if (!tipoAsistenciaRepository.existsById(tipoAsistenciaId)) {
                return ResponseEntity.badRequest().body(Map.of("mensaje", "El tipoAsistenciaId es inválido."));
            }
            // if (!tipoRegistroRepository.existsById(tipoRegistro)) {
            // return ResponseEntity.badRequest().body(Map.of("mensaje", "El tipoRegistro es
            // inválido."));
            // }

            RegistroAsistenciaEntity ent = new RegistroAsistenciaEntity();
            ent.setEmpleado(emp);
            ent.setNumeroEmpleado(numeroEmpleado);
            ent.setFechaInicio(fechaInicio);
            ent.setFechaFin(fechaFin);
            ent.setHoraInicio(horaInicio);
            ent.setHoraFin(horaFin);
            ent.setTipoAsistenciaId(tipoAsistenciaId);
            ent.setTipoRegistro(tipoRegistro);
            ent.setMotivo(motivo);
            ent.setDescripcion(descripcion);

            ent = registroAsistenciaRepository.save(ent);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of("mensaje", "Registro de asistencia creado correctamente.", "idRegistro", ent.getId()));

        } catch (Exception e) {
            log.error("Error al crear registro de asistencia: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("mensaje", "Ocurrió un error inesperado al crear el registro."));
        }
    }

    @Transactional(readOnly = true)
    public ResponseEntity<?> listarRegistrosAsistencia(
            Pageable pageable,
            String rfc,
            Integer tipoAsistenciaId,
            String nombreEmpleado,
            LocalDate desde,
            LocalDate hasta,
            String centroTrabajo,
            String numEmpleado,
            String tipoRegistro
    ) {
        try {
            if (pageable == null) {
                pageable = PageRequest.of(0, 20, Sort.by("id").descending());
            } else if (pageable.getSort().isUnsorted()) {
                pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by("id").descending());
            }

            if (desde != null && hasta != null && desde.isAfter(hasta)) {
                return ResponseEntity.badRequest()
                        .body(Map.of("mensaje", "El parámetro 'desde' no puede ser posterior a 'hasta'."));
            }

            Page<RegistroAsistenciaEntity> page = registroAsistenciaRepository.findByFiltrosNative(
                    rfc, tipoAsistenciaId, nombreEmpleado, desde, hasta,
                    centroTrabajo, numEmpleado, tipoRegistro, pageable
            );

            if (page.isEmpty()) {
                return ResponseEntity.noContent().build();
            }
            return ResponseEntity.ok(page);

        } catch (Exception e) {
            log.error("Error al listar registros de asistencia: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("mensaje", "Error al listar registros de asistencia."));
        }
    }


    @Transactional(readOnly = true)
    public ResponseEntity<?> obtenerRegistroAsistenciaPorId(Integer id) {
        try {
            return registroAsistenciaRepository.findById(id)
                    .<ResponseEntity<?>>map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.noContent().build());
        } catch (Exception e) {
            log.error("Error al obtener registro de asistencia id={}: {}", id, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("mensaje", "Error al obtener el registro de asistencia."));
        }
    }

    @Transactional(readOnly = true)
    public ResponseEntity<?> obtenerRegistroAsistenciaPorEmpleadoId(Integer id) {
        try {
            List<RegistroAsistenciaEntity> registros = registroAsistenciaRepository.findByEmpleado_IdNumeroEmpleado(id);

            if (registros.isEmpty()) {
                return ResponseEntity.noContent().build();
            }

            return ResponseEntity.ok(registros);

        } catch (Exception e) {
            log.error("Error al obtener registro de asistencia id={}: {}", id, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("mensaje", "Error al obtener el registro de asistencia."));
        }
    }

    @Transactional
    public ResponseEntity<?> actualizarRegistroAsistencia(
            Integer id,
            Integer idEmpleado,
            String numeroEmpleado,
            LocalDate fechaInicio,
            LocalDate fechaFin,
            LocalTime horaInicio,
            LocalTime horaFin,
            Integer tipoAsistenciaId,
            String tipoRegistro,
            String motivo,
            String descripcion) {
        try {
            if (id == null || idEmpleado == null || fechaInicio == null || fechaFin == null || horaInicio == null
                    || horaFin == null || tipoAsistenciaId == null || tipoRegistro == null) {
                return ResponseEntity.badRequest().body(Map.of(
                        "mensaje",
                        "id, idEmpleado, fechaInicio, fechaFin, horaInicio, horaFin, tipoAsistenciaId y tipoRegistro son obligatorios."));
            }
            if (fechaFin.isBefore(fechaInicio) || (fechaFin.isEqual(fechaInicio) && horaFin.isBefore(horaInicio))) {
                return ResponseEntity.badRequest().body(Map.of(
                        "mensaje", "La fecha/hora de fin no puede ser anterior a la fecha/hora de inicio."));
            }

            RegistroAsistenciaEntity ent = registroAsistenciaRepository.findById(id).orElse(null);
            if (ent == null)
                return ResponseEntity.notFound().build();

            EmpleadoEntity emp = empleadoRepository.findById(idEmpleado).orElse(null);
            if (emp == null) {
                return ResponseEntity.badRequest().body(Map.of("mensaje", "El empleado especificado no existe."));
            }

            if (!tipoAsistenciaRepository.existsById(tipoAsistenciaId)) {
                return ResponseEntity.badRequest().body(Map.of("mensaje", "tipoAsistenciaId inválido."));
            }
            // if (!tipoRegistroRepository.existsById(tipoRegistro)) {
            // return ResponseEntity.badRequest().body(Map.of("mensaje", "tipoRegistro
            // inválido."));
            // }

            ent.setEmpleado(emp);
            ent.setNumeroEmpleado(numeroEmpleado);
            ent.setFechaInicio(fechaInicio);
            ent.setFechaFin(fechaFin);
            ent.setHoraInicio(horaInicio);
            ent.setHoraFin(horaFin);
            ent.setTipoAsistenciaId(tipoAsistenciaId);
            ent.setTipoRegistro(tipoRegistro);
            ent.setMotivo(motivo);
            ent.setDescripcion(descripcion);

            registroAsistenciaRepository.save(ent);

            return ResponseEntity.ok(
                    Map.of("mensaje", "Registro de asistencia actualizado correctamente.", "idRegistro", ent.getId()));

        } catch (Exception e) {
            log.error("Error al actualizar registro de asistencia id={}: {}", id, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("mensaje", "Error al actualizar el registro de asistencia."));
        }
    }

    @Transactional
    public ResponseEntity<?> eliminarRegistroAsistencia(Integer id) {
        try {
            log.info("[DELETE registro_asistencia] id={}", id);
            var opt = registroAsistenciaRepository.findById(id);
            if (opt.isEmpty())
                return ResponseEntity.notFound().build();

            registroAsistenciaRepository.delete(opt.get());
            return ResponseEntity
                    .ok(Map.of("mensaje", "Registro de asistencia eliminado correctamente.", "idEliminado", id));
        } catch (org.springframework.dao.DataIntegrityViolationException dive) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                    "mensaje", "No se puede eliminar: el registro está en uso.",
                    "detalle", "Violación de integridad referencial (FK)"));
        } catch (Exception e) {
            log.error("Error al eliminar registro de asistencia id={}: {}", id, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("mensaje", "Error al eliminar el registro de asistencia."));
        }
    }

    public String iniciarImportAsync(MultipartFile file, Integer tipoAsistenciaId, String tipoRegistro)
            throws Exception {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Archivo vacío o no enviado (parte 'file').");
        }
        if (tipoAsistenciaId == null || tipoRegistro == null) {
            throw new IllegalArgumentException("tipo_asistencia_id y tipo_registro son obligatorios.");
        }
        if (!tipoAsistenciaRepository.existsById(tipoAsistenciaId)) {
            throw new IllegalArgumentException("tipo_asistencia_id inválido: " + tipoAsistenciaId);
        }
        // if (!tipoRegistroRepository.existsById(tipoRegistro)) {
        // throw new IllegalArgumentException("tipo_registro inválido: " +
        // tipoRegistro);
        // }

        String nombre = (file.getOriginalFilename() == null ? "" : file.getOriginalFilename()).toLowerCase();
        if (!nombre.endsWith(".xlsx")) {
            throw new IllegalArgumentException("Formato no soportado. Usa archivo .xlsx");
        }

        String id = java.util.UUID.randomUUID().toString();
        java.io.File tmp = java.nio.file.Files.createTempFile("asistencias-", "-" + nombre).toFile();
        file.transferTo(tmp);

        enProceso.put(id, true);
        log.info("[Async Asistencias] Iniciando tarea {} (TA={}, TR={})", id, tipoAsistenciaId, tipoRegistro);
        self.procesarAsync(id, tmp, tipoAsistenciaId, tipoRegistro);
        return id;
    }

    public boolean estaEnProceso(String id) {
        return enProceso.getOrDefault(id, false);
    }

    public RespuestaCargaAsistencias obtenerResultado(String id) {
        return resultados.get(id);
    }

    @Async("taskExecutor")
    public void procesarAsync(String id, java.io.File fichero, Integer tipoAsistenciaId, String tipoRegistro) {
        try (java.io.InputStream is = new java.io.FileInputStream(fichero)) {
            RespuestaCargaAsistencias resp = procesarExcelAsistencias(is, tipoAsistenciaId, tipoRegistro);
            resultados.put(id, resp);
            log.info("[Async Asistencias] Tarea finalizada {}", id);
        } catch (Exception e) {
            log.error("Error en proceso {}: {}", id, e.getMessage(), e);
            resultados.put(id, new RespuestaCargaAsistencias(
                    0, 0, 1,
                    java.util.List.of(java.util.Map.of("fila", 0, "error", "Error: " + e.getMessage()))));
        } finally {
            enProceso.put(id, false);
            try {
                fichero.delete();
            } catch (Exception ignore) {
            }
        }
    }

    public void generaMovimientosFalta( List<AltaInansistenciaDTO> lstInasistencias ){

        for( AltaInansistenciaDTO inasistencia : lstInasistencias ) {

            Long dias = 1L;
            if( inasistencia.getFechaInicio() != null && inasistencia.getFechaFin() !=null ) {
                dias = Utilities.getDiferenciaDiasEntreDosDate(inasistencia.getFechaInicio(), inasistencia.getFechaFin());
                dias = dias < 1L? 1:dias;
            }

            for( int i = 0 ; i< dias; i++ ) {

                NominaMotorEmpleadoOficioPensionAlimenticiaDTO incidencia = new NominaMotorEmpleadoOficioPensionAlimenticiaDTO();

                EmpleadoEntity empleado = empleadoRepository.findById(inasistencia.getIdNumeroEmpleado()).orElseThrow(()->new IllegalArgumentException("no se encuentra empleado"));

                if( inasistencia.getFechaInicio() != null)
                    incidencia.setDesde(Utilities.getPeriodo(inasistencia.getFechaInicio()));
                if( inasistencia.getFechaFin() != null)
                    incidencia.setHasta(Utilities.getPeriodo(inasistencia.getFechaFin()));




                incidencia.setMonto(calculaMonto(inasistencia.getIdNumeroEmpleado(),dias));
                incidencia.setEmpleadoId(inasistencia.getIdNumeroEmpleado().toString());
                incidencia.setPercepcion_id(Conceptos.INASISTENCIA.getId() + "");


                altaIncidenciasService.createNominaMotorEmpleadoOficio(incidencia);

                crearMovimientoParaRevisionNomina(TipoMovimientoRevisionNomina.DESCUENTO_FALTAS, empleado, null, Utilities.getStringFromDate(inasistencia.getFechaInicio()), Utilities.getStringFromDate(inasistencia.getFechaFin()), inasistencia.getPeriodoAplicacion().toString());

            }

        }

    }

    public Double calculaMonto(Integer empleadoId, long dias ){

        NominaMotorEmpladoPlazaEntity empleadoPlaza = nominaMotorEmpleadoPlazaRepository.findLastByEmpleadoId(empleadoId.intValue()).orElseThrow(()->new IllegalArgumentException("No existePlaza para el empleado: "+empleadoId.intValue()))  ;
        NominaMotorPlazaEntity plaza =  nominaMotorPlazaRepository.findById(empleadoPlaza.getPlazaId()).orElseThrow(()->new IllegalArgumentException("no existe plaza pare el empleado"));

        NominaMotorTipoTabuladorEntity tipoTabulador = tipoTabuladorRepository.findByIsActualTrue();

        List<NominaMotorTabuladoresEntity> tabuladoresActuales = tabuladoresRepository.findByTabuladorNombreIdAndCveFedIdAndPuestoIdAndCategoriaIdAndPercepcionId( tipoTabulador.getId(), plaza.getPuesto().getClaveFederalId().longValue(),plaza.getPuesto().getPuestoId().longValue(), plaza.getPuesto().getCategoriaId().longValue(), Conceptos.SUELDO.getId());

        tabuladoresActuales = tabuladoresActuales.stream().filter((t) -> t.getTabulador().getId() == TipoTabulador.CON_PLAN.getCodigo().longValue()).toList();

        return tabuladoresActuales.get(0).getAmmount().doubleValue() * dias;

    }

    public RespuestaCargaAsistencias procesarExcelAsistencias(java.io.InputStream is,
            Integer tipoAsistenciaId,
            String tipoRegistro) throws Exception {
        int procesadas = 0, insertadas = 0, omitidas = 0;
        java.util.List<java.util.Map<String, Object>> errores = new java.util.ArrayList<>();

        // Validaciones por si llaman directo:
        if (tipoAsistenciaId == null || tipoRegistro == null) {
            throw new IllegalArgumentException("tipo_asistencia_id y tipo_registro son obligatorios.");
        }
        if (!tipoAsistenciaRepository.existsById(tipoAsistenciaId)) {
            throw new IllegalArgumentException("tipo_asistencia_id inválido: " + tipoAsistenciaId);
        }
        // if (!tipoRegistroRepository.existsById(tipoRegistro)) {
        // throw new IllegalArgumentException("tipo_registro inválido: " +
        // tipoRegistro);
        // }

        try (org.apache.poi.ss.usermodel.Workbook wb = new org.apache.poi.xssf.usermodel.XSSFWorkbook(is)) {
            org.apache.poi.ss.usermodel.Sheet sheet = (wb.getNumberOfSheets() > 0) ? wb.getSheetAt(0) : null;
            if (sheet == null)
                throw new IllegalArgumentException("El Excel no contiene hojas.");

            int firstDataRow = 1;

            for (int r = firstDataRow; r <= sheet.getLastRowNum(); r++) {
                org.apache.poi.ss.usermodel.Row row = sheet.getRow(r);
                if (row == null)
                    continue;
                procesadas++;
                try {
                    Integer idEmpleado = getInteger(row.getCell(0));
                    String numeroEmpleado = getString(row.getCell(1));
                    java.time.LocalDate inicio = getLocalDate(row.getCell(2), "fecha_inicio");
                    java.time.LocalDate fin = getLocalDate(row.getCell(3), "fecha_fin");

                    if (fin.isBefore(inicio)) {
                        throw new IllegalArgumentException("La fecha 'fin' no puede ser anterior a 'inicio'.");
                    }

                    // Resolver empleado por id o número
                    rh.core.persistence.model.EmpleadoEntity empleado = null;
                    if (idEmpleado != null) {
                        empleado = empleadoRepository.findById(idEmpleado).orElse(null);
                    }
                    if (empleado == null && numeroEmpleado != null && !numeroEmpleado.isBlank()) {
                        try {
                            empleado = empleadoRepository.findByNumeroEmpleado(numeroEmpleado).orElse(null);
                        } catch (Exception ignore) {
                        }
                    }
                    if (empleado == null) {
                        throw new IllegalArgumentException(
                                "No se encontró el empleado (id_empleado o numero_empleado).");
                    }

                    rh.core.persistence.model.RegistroAsistenciaEntity ent = new rh.core.persistence.model.RegistroAsistenciaEntity();
                    ent.setEmpleado(empleado);
                    ent.setNumeroEmpleado(numeroEmpleado);
                    ent.setFechaInicio(inicio);
                    ent.setFechaFin(fin);
                    ent.setTipoAsistenciaId(tipoAsistenciaId);
                    ent.setTipoRegistro(tipoRegistro);

                    registroAsistenciaRepository.save(ent);
                    insertadas++;

                } catch (Exception exFila) {
                    omitidas++;
                    errores.add(java.util.Map.of("fila", r + 1, "error", exFila.getMessage()));
                }
            }
        }
        return new RespuestaCargaAsistencias(procesadas, insertadas, omitidas, errores);
    }

    private LocalDate getLocalDate(Cell cell, String nombreCampo) {
        if (cell == null)
            throw new IllegalArgumentException("El campo '" + nombreCampo + "' es obligatorio.");
        if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
            return cell.getDateCellValue().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        }
        if (cell.getCellType() == CellType.STRING) {
            String s = cell.getStringCellValue().trim();
            if (s.isEmpty())
                throw new IllegalArgumentException("El campo '" + nombreCampo + "' es obligatorio.");
            try {
                return LocalDate.parse(s);
            } catch (Exception ignore) {
            }
            String[] p = s.split("[/\\-]");
            if (p.length == 3) {
                if (p[0].length() == 4)
                    return LocalDate.of(Integer.parseInt(p[0]), Integer.parseInt(p[1]), Integer.parseInt(p[2]));
                return LocalDate.of(Integer.parseInt(p[2]), Integer.parseInt(p[1]), Integer.parseInt(p[0]));
            }
        }
        throw new IllegalArgumentException(
                "Formato de fecha inválido para '" + nombreCampo + "'. Usa yyyy-MM-dd o dd/MM/yyyy.");
    }

    public String iniciarImportDiasFestivosAsync(MultipartFile file) throws Exception {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Archivo vacío o no enviado (parte 'file').");
        }
        String nombre = (file.getOriginalFilename() == null ? "" : file.getOriginalFilename()).toLowerCase();
        if (!nombre.endsWith(".xlsx")) {
            throw new IllegalArgumentException("Formato no soportado. Usa archivo .xlsx");
        }

        String id = java.util.UUID.randomUUID().toString();
        File tmp = java.nio.file.Files.createTempFile("dias-festivos-", "-" + nombre).toFile();
        file.transferTo(tmp);

        enProcesoFestivos.put(id, true);
        log.info("[Async DF] Iniciando tarea {}", id);
        self.procesarDiasFestivosAsync(id, tmp);
        return id;
    }

    @Async("taskExecutor")
    public void procesarDiasFestivosAsync(String id, File fichero) {
        try (InputStream is = new FileInputStream(fichero)) {
            Map<String, Object> resp = procesarExcelDiasFestivos(is);
            resultadosFestivos.put(id, resp);
            log.info("[Async DF] Tarea finalizada {}", id);
        } catch (Exception e) {
            log.error("[Async DF] Error en proceso {}: {}", id, e.getMessage(), e);
            resultadosFestivos.put(id, Map.of(
                    "procesadas", 0, "insertadas", 0, "actualizadas", 0, "omitidas", 1,
                    "errores", List.of(Map.of("fila", 0, "error", "Error: " + e.getMessage()))));
        } finally {
            enProcesoFestivos.put(id, false);
            try {
                fichero.delete();
            } catch (Exception ignore) {
            }
        }
    }

    public Boolean estaEnProcesoDiasFestivos(String id) {
        if (!enProcesoFestivos.containsKey(id) && !resultadosFestivos.containsKey(id))
            return null;
        return enProcesoFestivos.getOrDefault(id, false);
    }

    public Map<String, Object> obtenerResultadoDiasFestivos(String id) {
        return resultadosFestivos.get(id);
    }

    @Transactional
    public Map<String, Object> procesarExcelDiasFestivos(InputStream is) throws Exception {
        int procesadas = 0, insertadas = 0, actualizadas = 0, omitidas = 0;
        List<Map<String, Object>> errores = new java.util.ArrayList<>();

        try (Workbook wb = new XSSFWorkbook(is)) {
            Sheet sheet = wb.getNumberOfSheets() > 0 ? wb.getSheetAt(0) : null;
            if (sheet == null)
                throw new IllegalArgumentException("El Excel no contiene hojas.");

            int firstDataRow = 1;

            for (int r = firstDataRow; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null)
                    continue;
                procesadas++;
                try {
                    String nombre = getString(row.getCell(0));
                    if (nombre == null || nombre.isBlank()) {
                        throw new IllegalArgumentException("El campo 'nombre' es obligatorio.");
                    }

                    LocalDate ldFecha = getLocalDateFlexible(row.getCell(1), "fecha");
                    if (ldFecha == null) {
                        throw new IllegalArgumentException(
                                "Fecha inválida o vacía (soporta yyyy-MM-dd, dd/MM/yyyy o fecha de Excel).");
                    }
                    Integer periodo = getIntegerRequired(row.getCell(2), "periodo");

                    var existente = diasFestivosRepository.findByNombreIgnoreCaseAndPeriodo(nombre.trim(), periodo);
                    if (existente.isPresent()) {
                        DiasFestivosEntity ent = existente.get();
                        ent.setFecha(java.sql.Date.valueOf(ldFecha));
                        diasFestivosRepository.save(ent);
                        actualizadas++;
                    } else {
                        DiasFestivosEntity ent = new DiasFestivosEntity();
                        ent.setNombre(nombre.trim());
                        ent.setFecha(java.sql.Date.valueOf(ldFecha));
                        ent.setPeriodo(periodo);
                        diasFestivosRepository.save(ent);
                        insertadas++;
                    }
                } catch (Exception exFila) {
                    omitidas++;
                    errores.add(Map.of("fila", r + 1, "error", exFila.getMessage()));
                }
            }
        }

        return Map.of(
                "procesadas", procesadas,
                "insertadas", insertadas,
                "actualizadas", actualizadas,
                "omitidas", omitidas,
                "errores", errores);
    }

    private String getString(Cell c) {
        if (c == null)
            return null;
        return switch (c.getCellType()) {
            case STRING -> c.getStringCellValue().trim();
            case NUMERIC -> (org.apache.poi.ss.usermodel.DateUtil.isCellDateFormatted(c))
                    ? c.getDateCellValue().toString()
                    : String.valueOf((long) c.getNumericCellValue());
            case BOOLEAN -> String.valueOf(c.getBooleanCellValue());
            case FORMULA -> {
                var ec = c.getSheet().getWorkbook().getCreationHelper().createFormulaEvaluator().evaluateInCell(c);

                yield getString(ec);
            }
            default -> null;

        };
    }

    private boolean crearMovimientoParaRevisionNomina(TipoMovimientoRevisionNomina tipoMovRev, EmpleadoEntity empleado, NominaMotorPlazaEntity plazaNominas, String fechaInicio, String fechaFin, String  periodo){

        return movimientosRevisionNominaService.crearMovimientoParaRevisionNomina(tipoMovRev, empleado, plazaNominas, fechaInicio, fechaFin, periodo);

    }

    private Integer getIntegerRequired(Cell c, String nombreCampo) {
        Integer v = getInteger(c);
        if (v == null)
            throw new IllegalArgumentException("Campo obligatorio: " + nombreCampo);
        return v;
    }

    private Integer getInteger(Cell c) {
        if (c == null)
            return null;
        return switch (c.getCellType()) {
            case NUMERIC -> (int) Math.round(c.getNumericCellValue());
            case STRING -> {
                String s = c.getStringCellValue().trim();
                yield (s.isEmpty() ? null : Integer.parseInt(s));
            }
            case FORMULA -> {
                var ec = c.getSheet().getWorkbook().getCreationHelper().createFormulaEvaluator().evaluateInCell(c);

                yield getInteger(ec);
            }
            default -> null;

        };
    }

    private LocalDate getLocalDateFlexible(Cell c, String nombreCampo) {
        if (c == null)
            return null;
        try {
            if (c.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(c)) {
                return c.getDateCellValue().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            }
            String s = getString(c);
            if (s == null || s.isBlank())
                return null;
            try {
                return LocalDate.parse(s);
            } catch (Exception ignore) {
            }
            try {
                var fmt = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");
                return LocalDate.parse(s, fmt);
            } catch (Exception ignore) {
            }
            throw new IllegalArgumentException("Formato de fecha no reconocido para '" + nombreCampo + "'");
        } catch (Exception e) {
            throw new IllegalArgumentException("Fecha inválida en '" + nombreCampo + "': " + e.getMessage());
        }
    }
}
