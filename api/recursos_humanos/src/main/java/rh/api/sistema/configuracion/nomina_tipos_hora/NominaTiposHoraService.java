package rh.api.sistema.configuracion.nomina_tipos_hora;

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
import rh.core.persistence.model.NominaTiposHoraEntity;
import rh.core.persistence.repository.NominaTiposHoraRepository;

@Service
@Slf4j
public class NominaTiposHoraService {

    @Autowired
    private NominaTiposHoraRepository nominaTiposHoraRepository;

    public ResponseEntity<?> obtenerTiposHoraPorId(final Integer id) throws Exception {
        if (id == null) {
            throw new IllegalArgumentException("El ID del tipo Hora no puede ser null.");
        }

        try {
            Optional<NominaTiposHoraEntity> resultTC = nominaTiposHoraRepository.findById(id);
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

    public List<NominaTiposHoraEntity> obtenerTiposHora() throws Exception {
        try {
            return nominaTiposHoraRepository.findAll();
        } catch (DataAccessException e) {
            log.error("Error al obtener tipo Hora: {}", e.getMessage(), e);
            throw new DataRetrievalFailureException("Ocurrió un error al obtener la lista de tipos Hora.", e);
        } catch (Exception e) {
            log.error("Error inesperado en el método obtenerTipoHora: {}", e.getMessage(), e);
            throw new Exception("Ocurrió un error inesperado al obtener la lista de Tipo de Hora.", e);
        }
    }

    public NominaTiposHoraEntity guardarTiposHora(final NominaTiposHoraEntity request) throws Exception {
        try {
            if (request == null) {
                throw new IllegalArgumentException("El request no puede ser null.");
            }

            NominaTiposHoraEntity tipoCt = nominaTiposHoraRepository.findById(
                            request.getId() != null ? Math.toIntExact(request.getId()) : 0)
                    .orElse(new NominaTiposHoraEntity());

            actualizarDatosTiposHora(tipoCt, request);

            // Guardar y devolver la entidad actualizada
            return nominaTiposHoraRepository.saveAndFlush(tipoCt);

        } catch (Exception e) {
            log.error("Error al guardar o actualizar Tipo de Hora: {}", e.getMessage(), e);
            throw new Exception("Ocurrió un error inesperado al guardar o actualizar el Tipo de Hora.", e);
        }
    }

    private void actualizarDatosTiposHora(NominaTiposHoraEntity tipoCT, NominaTiposHoraEntity request) {
        tipoCT.setClave(request.getClave());
        tipoCT.setDescripcion(request.getDescripcion());
    }

    public boolean eliminarTiposHoraPorId(final Integer id) {
        return nominaTiposHoraRepository.findById(id)
                .map(tipoHora -> {
                    nominaTiposHoraRepository.delete(tipoHora);
                    log.info("Tipo de Hora con ID: " + id + " eliminado exitosamente.");
                    return true;
                })
                .orElseGet(() -> {
                    log.info("No se encontró el Tipo de Hora con el ID: " + id);
                    return false;
                });
    }
}
