package rh.api.sistema.configuracion.nomina_tipos_regimen;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataRetrievalFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;
import rh.core.exception.ErrorResponse;
import rh.core.persistence.model.NominaTiposRegimenEntity;
import rh.core.persistence.repository.NominaTiposRegimenRepository;

@Service
@Slf4j
public class NominaTiposRegimenService {

    @Autowired
    private NominaTiposRegimenRepository nominaTiposRegimenRepository;

    public ResponseEntity<?> obtenerTiposRegimenPorId(final Integer id) throws Exception {
        if (id == null) {
            throw new IllegalArgumentException("El ID del tipo régimen no puede ser null.");
        }

        try {
            Optional<NominaTiposRegimenEntity> resultTC = nominaTiposRegimenRepository.findById(id);

            if(resultTC.isPresent()){
                return ResponseEntity.ok(resultTC.get());
            } else {
                ErrorResponse errorResponse = new ErrorResponse();
                errorResponse.setError("205");
                errorResponse.setMessage("Id no encontrado en la base de datos.");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(errorResponse);
            }

            
        } catch (DataAccessException e) {
            log.error("Error al acceder a la base de datos: {}", e.getMessage(), e);
            ErrorResponse errorResponse = new ErrorResponse();
            errorResponse.setError("205");
            errorResponse.setMessage("Ocurrió un error inesperado.");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse);
        } catch (Exception e) {
            log.error("Ocurrió un error inesperado: {}", e.getMessage(), e);
            ErrorResponse errorResponse = new ErrorResponse();
            errorResponse.setError("205");
            errorResponse.setMessage("Ocurrió un error inesperado.");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse);
        }
    }

    public List<NominaTiposRegimenEntity> obtenerTiposRegimen() throws Exception {
        try {
            return nominaTiposRegimenRepository.findAll();
        } catch (DataAccessException e) {
            log.error("Error al obtener tipo régimen: {}", e.getMessage(), e);
            throw new DataRetrievalFailureException("Ocurrió un error al obtener la lista de tipos régimen.", e);
        } catch (Exception e) {
            log.error("Error inesperado en el método obtenerTiposRegimen: {}", e.getMessage(), e);
            throw new Exception("Ocurrió un error inesperado al obtener la lista de Tipo de régimen.", e);
        }
    }

    public NominaTiposRegimenEntity guardarTiposRegimen(final NominaTiposRegimenEntity request) throws Exception {
        try {
            if (request == null) {
                throw new IllegalArgumentException("El request no puede ser null.");
            }

            NominaTiposRegimenEntity tipoCt = nominaTiposRegimenRepository.findById(
                            request.getId() != null ? Math.toIntExact(request.getId()) : 0)
                    .orElse(new NominaTiposRegimenEntity());

            actualizarDatosTiposRegimen(tipoCt, request);

            // Guardar y devolver la entidad actualizada
            return nominaTiposRegimenRepository.saveAndFlush(tipoCt);

        } catch (Exception e) {
            log.error("Error al guardar o actualizar Tipo de régimen: {}", e.getMessage(), e);
            throw new Exception("Ocurrió un error inesperado al guardar o actualizar el Tipo de régimen.", e);
        }
    }

    private void actualizarDatosTiposRegimen(NominaTiposRegimenEntity tipoCT, NominaTiposRegimenEntity request) {
        tipoCT.setClave(request.getClave());
        tipoCT.setDescripcion(request.getDescripcion());
    }

    public boolean eliminarTiposRegimenPorId(final Integer id) {
        return nominaTiposRegimenRepository.findById(id)
                .map(tiposRegimen -> {
                    nominaTiposRegimenRepository.delete(tiposRegimen);
                    log.info("Tipo de régimen con ID: " + id + " eliminado exitosamente.");
                    return true;
                })
                .orElseGet(() -> {
                    log.info("No se encontró el Tipo de régimen con el ID: " + id);
                    return false;
                });
    }
}
