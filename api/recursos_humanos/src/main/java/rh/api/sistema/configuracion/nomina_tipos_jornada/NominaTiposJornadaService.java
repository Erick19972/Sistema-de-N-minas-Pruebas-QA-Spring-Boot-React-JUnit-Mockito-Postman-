package rh.api.sistema.configuracion.nomina_tipos_jornada;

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
import rh.core.persistence.model.NominaTiposJornadaEntity;
import rh.core.persistence.repository.NominaTiposJornadaRepository;

@Service
@Slf4j
public class NominaTiposJornadaService {

    @Autowired
    private NominaTiposJornadaRepository nominaTiposJornadaRepository;

    public ResponseEntity<?> obtenerTiposJornadaPorId(final Integer id) throws Exception {
        if (id == null) {
            throw new IllegalArgumentException("El ID del tipo Jornada no puede ser null.");
        }

        try {
            Optional<NominaTiposJornadaEntity> resultTC = nominaTiposJornadaRepository.findById(id);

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

    public List<NominaTiposJornadaEntity> obtenerTiposJornada() throws Exception {
        try {
            return nominaTiposJornadaRepository.findAll();
        } catch (DataAccessException e) {
            log.error("Error al obtener tipo Jornada: {}", e.getMessage(), e);
            throw new DataRetrievalFailureException("Ocurrió un error al obtener la lista de tipos jornada.", e);
        } catch (Exception e) {
            log.error("Error inesperado en el método obtenerTipoJornada: {}", e.getMessage(), e);
            throw new Exception("Ocurrió un error inesperado al obtener la lista de Tipo de jornada.", e);
        }
    }

    public NominaTiposJornadaEntity guardarTiposJornada(final NominaTiposJornadaEntity request) throws Exception {
        try {
            if (request == null) {
                throw new IllegalArgumentException("El request no puede ser null.");
            }

            NominaTiposJornadaEntity tipoCt = nominaTiposJornadaRepository.findById(
                            request.getId() != null ? Math.toIntExact(request.getId()) : 0)
                    .orElse(new NominaTiposJornadaEntity());

            actualizarDatosTiposJornada(tipoCt, request);

            // Guardar y devolver la entidad actualizada
            return nominaTiposJornadaRepository.saveAndFlush(tipoCt);

        } catch (Exception e) {
            log.error("Error al guardar o actualizar Tipo de Jornada: {}", e.getMessage(), e);
            throw new Exception("Ocurrió un error inesperado al guardar o actualizar el Tipo de jornada.", e);
        }
    }

    private void actualizarDatosTiposJornada(NominaTiposJornadaEntity tipoCT, NominaTiposJornadaEntity request) {
        tipoCT.setClave(request.getClave());
        tipoCT.setDescripcion(request.getDescripcion());
    }

    public boolean eliminarTiposJornadaPorId(final Integer id) {
        return nominaTiposJornadaRepository.findById(id)
                .map(tipoJornada -> {
                    nominaTiposJornadaRepository.delete(tipoJornada);
                    log.info("Tipo de jornada con ID: " + id + " eliminado exitosamente.");
                    return true;
                })
                .orElseGet(() -> {
                    log.info("No se encontró el Tipo de Jornada con el ID: " + id);
                    return false;
                });
    }
}
