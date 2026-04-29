package rh.api.sistema.configuracion.nomina_tipos_riesgo_puesto;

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
import rh.core.persistence.model.NominaTiposRiesgoPuestoEntity;
import rh.core.persistence.repository.NominaTiposRiesgoPuestoRepository;

@Service
@Slf4j
public class NominaTiposRiesgoPuestoService {

    @Autowired
    private NominaTiposRiesgoPuestoRepository nominaTiposRiesgoPuestoRepository;

    public ResponseEntity<?> obtenerTiposRiesgoPuestoPorId(final Integer id) throws Exception {
        if (id == null) {
            throw new IllegalArgumentException("El ID del tipo riesgo puesto no puede ser null.");
        }

        try {
            Optional<NominaTiposRiesgoPuestoEntity> resultTC = nominaTiposRiesgoPuestoRepository.findById(id);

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

    public List<NominaTiposRiesgoPuestoEntity> obtenerTiposRiesgoPuesto() throws Exception {
        try {
            return nominaTiposRiesgoPuestoRepository.findAll();
        } catch (DataAccessException e) {
            log.error("Error al obtener tipo riesgo puesto: {}", e.getMessage(), e);
            throw new DataRetrievalFailureException("Ocurrió un error al obtener la lista de tipos riesgo puesto.", e);
        } catch (Exception e) {
            log.error("Error inesperado en el método obtenerTiposRiesgoPuesto: {}", e.getMessage(), e);
            throw new Exception("Ocurrió un error inesperado al obtener la lista de Tipo de riesgo puesto.", e);
        }
    }

    public NominaTiposRiesgoPuestoEntity guardarTiposRiesgoPuesto(final NominaTiposRiesgoPuestoEntity request) throws Exception {
        try {
            if (request == null) {
                throw new IllegalArgumentException("El request no puede ser null.");
            }

            NominaTiposRiesgoPuestoEntity tipoCt = nominaTiposRiesgoPuestoRepository.findById(
                            request.getId() != null ? Math.toIntExact(request.getId()) : 0)
                    .orElse(new NominaTiposRiesgoPuestoEntity());

            actualizarDatosTiposRiesgoPuesto(tipoCt, request);

            // Guardar y devolver la entidad actualizada
            return nominaTiposRiesgoPuestoRepository.saveAndFlush(tipoCt);

        } catch (Exception e) {
            log.error("Error al guardar o actualizar Tipo de riesgo puesto: {}", e.getMessage(), e);
            throw new Exception("Ocurrió un error inesperado al guardar o actualizar el Tipo de riesgo puesto.", e);
        }
    }

    private void actualizarDatosTiposRiesgoPuesto(NominaTiposRiesgoPuestoEntity tipoCT, NominaTiposRiesgoPuestoEntity request) {
        tipoCT.setClave(request.getClave());
        tipoCT.setDescripcion(request.getDescripcion());
    }

    public boolean eliminarTiposRiesgoPuestoPorId(final Integer id) {
        return nominaTiposRiesgoPuestoRepository.findById(id)
                .map(tiposRiesgoPuesto -> {
                    nominaTiposRiesgoPuestoRepository.delete(tiposRiesgoPuesto);
                    log.info("Tipo de riesgo puesto con ID: " + id + " eliminado exitosamente.");
                    return true;
                })
                .orElseGet(() -> {
                    log.info("No se encontró el Tipo de riesgo puesto con el ID: " + id);
                    return false;
                });
    }
}
