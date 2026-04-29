package rh.api.sistema.configuracion.notas;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rh.core.persistence.model.NotaEntity;
import rh.core.persistence.repository.NotaRepository;

import java.sql.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Slf4j
public class NotasService {

    @Autowired
    private NotaRepository notaRepository;

    /**
     * Guarda una nueva nota en la base de datos.
     * - Establece automáticamente la fecha de creación.
     * - Si la nota viene como revisada, se asignan también la fecha y el usuario de revisión.
     *
     * @param nota objeto de tipo NotaEntity con los datos a guardar
     * @return ResponseEntity con mensaje y datos de la nota guardada
     */
    @Transactional
    public ResponseEntity<?> crearNota(NotaEntity nota) {
        try {
            nota.setFechaCreacion(new Date(System.currentTimeMillis()));

            if (nota.getRevisada() != null && nota.getRevisada()) {
                nota.setFechaRevision(new Date(System.currentTimeMillis()));
            } else {
                nota.setRevisada(false);
                nota.setFechaRevision(null);
                nota.setUsuarioRevisionId(null);
            }

            NotaEntity guardada = notaRepository.save(nota);

            return ResponseEntity.ok(Map.of(
                    "mensaje", "Nota creada exitosamente.",
                    "idNota", guardada.getId(),
                    "fechaCreacion", guardada.getFechaCreacion(),
                    "revisada", guardada.getRevisada()
            ));
        } catch (Exception e) {
            log.error("Error al guardar nota: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Error al guardar la nota."));
        }
    }

    /**
     * Actualiza una nota existente por su ID.
     * - Permite modificar descripción, estado de revisión y usuario de revisión.
     * - Si revisada = true, actualiza la fecha de revisión.
     *
     * @param notaActualizada objeto NotaEntity con el ID y campos a modificar
     * @return ResponseEntity con mensaje de éxito o error
     */
    @Transactional
    public ResponseEntity<?> actualizarNota(NotaEntity notaActualizada) {
        try {
            Optional<NotaEntity> optional = notaRepository.findById(notaActualizada.getId());
            if (optional.isEmpty()) {
                return ResponseEntity.status(404).body(
                        Map.of("error", "La nota con ID " + notaActualizada.getId() + " no existe."));
            }

            NotaEntity notaExistente = optional.get();

            notaExistente.setDescripcion(notaActualizada.getDescripcion());

            if (notaActualizada.getRevisada() != null && notaActualizada.getRevisada()) {
                notaExistente.setRevisada(true);
                notaExistente.setUsuarioRevisionId(notaActualizada.getUsuarioRevisionId());
                notaExistente.setFechaRevision(new Date(System.currentTimeMillis()));
            } else {
                notaExistente.setRevisada(false);
                notaExistente.setFechaRevision(null);
                notaExistente.setUsuarioRevisionId(null);
            }

            notaRepository.save(notaExistente);

            Map<String, Object> response = new HashMap<>();
            response.put("mensaje", "Nota actualizada correctamente.");
            response.put("idNota", notaExistente.getId());
            response.put("revisada", notaExistente.getRevisada());
            response.put("fechaRevision", notaExistente.getFechaRevision());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error al actualizar nota: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Error al actualizar la nota."));
        }
    }

    /**
     * Obtiene todas las notas que coincidan con un trámite y un tipo de nota específico.
     *
     * @param tramiteEmpleadoId ID del trámite del empleado
     * @param tipoNotaId ID del tipo de nota
     * @return ResponseEntity con lista de notas o mensaje si no hay resultados
     */
    @Transactional(readOnly = true)
    public List<NotaEntity> obtenerNotasPorTramiteYTipo(Integer tramiteEmpleadoId, Integer tipoNotaId) {
        try {
            return notaRepository.findAllByTramiteEmpleadoIdAndTipoNotaId(tramiteEmpleadoId, tipoNotaId);
        } catch (Exception e) {
            log.error("Error al consultar notas: {}", e.getMessage(), e);
            return java.util.Collections.emptyList();
        }
    }

    /**
     * Elimina una nota por su ID si existe.
     *
     * @param notaId ID de la nota a eliminar
     * @return ResponseEntity con mensaje de éxito o error si no existe
     */
    @Transactional
    public ResponseEntity<?> eliminarNota(Integer notaId) {
        try {
            boolean existe = notaRepository.existsById(notaId);
            if (!existe) {
                return ResponseEntity.status(404).body(Map.of(
                        "error", "La nota con ID " + notaId + " no existe."
                ));
            }

            notaRepository.deleteById(notaId);
            return ResponseEntity.ok(Map.of(
                    "mensaje", "Nota eliminada correctamente.",
                    "idNotaEliminada", notaId
            ));
        } catch (Exception e) {
            log.error("Error al eliminar nota: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Error al eliminar la nota."));
        }
    }

    /**
     * Obtiene notas filtradas por trámite, tipo de nota y estado de revisión.
     *
     * @param tramiteEmpleadoId ID del trámite del empleado
     * @param tipoNotaId ID del tipo de nota
     * @param revisado true para notas revisadas, false para no revisadas
     * @return lista filtrada o mensaje si no hay resultados
     */
    @Transactional(readOnly = true)
    public ResponseEntity<?> obtenerNotasPorTramiteTipoYRevisado(Integer tramiteEmpleadoId, Integer tipoNotaId, Boolean revisado) {
        try {
            List<NotaEntity> notas = notaRepository.findAllByTramiteEmpleadoIdAndTipoNotaIdAndRevisada(
                    tramiteEmpleadoId, tipoNotaId, revisado);

            if (notas.isEmpty()) {
                return ResponseEntity.status(404).body(Map.of(
                        "mensaje", "No se encontraron notas con los criterios especificados."));
            }

            return ResponseEntity.ok(notas);
        } catch (Exception e) {
            log.error("Error al consultar notas por revisión: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Error al obtener las notas."));
        }
    }

    @Transactional(readOnly = true)
    public List<NotaEntity> obtenerNotasPorEmpleadoYJobId( Integer empleadoId, String jobId, Integer tipoNotaId){
            return notaRepository.findAllByIdNumeroEmpleadoAndJobIdAndTipoNotaId(empleadoId, jobId, tipoNotaId);
    }

    @Transactional(readOnly = true)
    public List<NotaEntity> obtenerNotasPorJobId( String jobId, Integer tipoNotaId){
        return notaRepository.findAllByJobIdAndTipoNotaId(jobId, tipoNotaId);
    }

    @Transactional(readOnly = true)
    public List<NotaEntity> obtenerNotasPorEmpleadoYTipo(Integer empleadoId, Integer tipoNotaId){
        try { return notaRepository.findAllByIdNumeroEmpleadoAndTipoNotaId(empleadoId, tipoNotaId); }
        catch (Exception e){ log.error("Error notas por empleado/tipo", e); return java.util.Collections.emptyList(); }
    }


}
