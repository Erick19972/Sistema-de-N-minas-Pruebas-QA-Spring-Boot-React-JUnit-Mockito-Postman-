package rh.api.sistema.configuracion.procesos_altas;

import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import rh.core.persistence.model.VacantesEntity;
import rh.core.persistence.repository.VacantesRepository;

import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class VacantesService {
    private final VacantesRepository thVacantesRepository;

    public VacantesService(VacantesRepository thVacantesRepository) {
        this.thVacantesRepository = thVacantesRepository;
    }

    /**
     * Obtiene todas las vacantes con estatus 'Abierta'.
     * @return Lista de vacantes con estatus "Abierta" o un error en caso de fallo.
     */
    public ResponseEntity<?> getVacantesAbiertas() {
        try {
            List<VacantesEntity> vacantes = thVacantesRepository.findByEstatus("Abierta");
            if (vacantes.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No hay vacantes abiertas disponibles.");
            }
            return ResponseEntity.ok(vacantes);
        } catch (Exception e) {
            log.error("Error al obtener vacantes abiertas: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al obtener vacantes abiertas.");
        }
    }

    /**
     * Obtiene todas las vacantes con estatus '?'.
     * @return Lista de vacantes con estatus indicado en parametro o un error en caso de fallo.
     */
    public ResponseEntity<?> getVacantesByEstatus(String status) {
        try {

            if (status == null || status.trim().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("El estatus no puede ser nula o vacío.");
            }

            List<VacantesEntity> vacantes = thVacantesRepository.findByEstatus(status);
            if (vacantes.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No hay vacantes disponibles.");
            }
            return ResponseEntity.ok(vacantes);
        } catch (Exception e) {
            log.error("Error al obtener vacantes: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al obtener vacantes.");
        }
    }

    /**
     * Obtiene todas las vacantes .
     * @return Lista de vacantes o un error en caso de fallo.
     */
    public ResponseEntity<?> getVacantesAll() {
        try {
            List<VacantesEntity> vacantes = thVacantesRepository.findAll();
            if (vacantes.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No hay vacantes disponibles.");
            }
            return ResponseEntity.ok(vacantes);
        } catch (Exception e) {
            log.error("Error al obtener todas las vacantes : {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al obtener todas las vacantes.");
        }
    }

    /**
     * Actualiza una vacante por clave federal, asignando RFC, estado trámite y tipo de personal.
     * @param claveFederal Clave federal de la vacante.
     * @param rfc RFC del empleado asignado.
     * @param tipoPersonal Tipo de personal (Docente o PAE).
     * @return `ResponseEntity` con mensaje de éxito o error.
     */
    @Transactional
    public ResponseEntity<?> updateVacanteByClaveFederal(String claveFederal, String rfc, String tipoPersonal) {
        try {
            if (claveFederal == null || claveFederal.trim().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("La clave federal no puede ser nula o vacía.");
            }
            if (rfc == null || rfc.trim().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("El RFC no puede ser nulo o vacío.");
            }
            if (tipoPersonal == null || tipoPersonal.trim().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("El tipo de personal no puede ser nulo o vacío.");
            }

            int updatedRows = thVacantesRepository.updateVacanteByClaveFederal(claveFederal, rfc, tipoPersonal);
            if (updatedRows > 0) {
                return ResponseEntity.ok("Vacante actualizada correctamente.");
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("No se encontró una vacante con la clave federal proporcionada.");
            }
        } catch (Exception e) {
            log.error("Error al actualizar vacante con clave federal {}: {}", claveFederal, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al actualizar la vacante.");
        }
    }

    /**
     * Obtiene las vacantes asignadas a un empleado según su RFC.
     * @param rfc RFC del empleado.
     * @return Lista de vacantes asignadas al RFC especificado o un error si no se encuentran registros.
     */
    public ResponseEntity<?> getVacanteByRFC(String rfc) {
        try {
            if (rfc == null || rfc.trim().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("El RFC no puede ser nulo o vacío.");
            }

            List<VacantesEntity> vacantes = thVacantesRepository.findByRfc(rfc);
            if (vacantes.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("No se encontraron vacantes asociadas al RFC proporcionado.");
            }
            return ResponseEntity.ok(vacantes);
        } catch (Exception e) {
            log.error("Error al obtener vacantes por RFC {}: {}", rfc, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al obtener vacantes por RFC.");
        }
    }

    /**
     * Obtiene todas las vacantes con estado de trámite no nulo y estatus "En proceso".
     * @return Lista de vacantes en trámite o mensaje de error.
     */
    public ResponseEntity<?> getVacantesByEstadoTramite() {
        try {
            List<VacantesEntity> vacantes = thVacantesRepository.findByEstadoTramiteIsNotNullAndEstatus("En proceso");
            if (vacantes.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No hay vacantes en proceso.");
            }
            return ResponseEntity.ok(vacantes);
        } catch (Exception e) {
            log.error("Error al obtener vacantes en proceso: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al obtener vacantes en proceso.");
        }
    }


    /**
     * Obtiene las vacantes asignada según su ID.
     * @param id ID de la vacante.
     * @return vacante asignadas al ID especificado o un error si no se encuentran registros.
     */
    public ResponseEntity<?> getVacanteByID(Integer id) {
        try {
            if (id == null || id == 0) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("El ID no puede ser nulo o cero.");
            }

            Optional<VacantesEntity> vacantes = thVacantesRepository.findById(id);
            if (vacantes.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("No se encontraron vacantes asociadas al ID proporcionado.");
            }
            return ResponseEntity.ok(vacantes);
        } catch (Exception e) {
            log.error("Error al obtener vacantes por ID {}: {}", id, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al obtener vacantes por ID.");
        }
    }

}
