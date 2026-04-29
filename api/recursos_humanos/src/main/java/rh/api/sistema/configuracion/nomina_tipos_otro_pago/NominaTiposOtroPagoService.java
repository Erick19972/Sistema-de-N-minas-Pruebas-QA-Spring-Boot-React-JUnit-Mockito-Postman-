package rh.api.sistema.configuracion.nomina_tipos_otro_pago;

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
import rh.core.persistence.model.NominaTiposOtroPagoEntity;
import rh.core.persistence.repository.NominaTiposOtroPagoRepository;

@Service
@Slf4j
public class NominaTiposOtroPagoService {

    @Autowired
    private NominaTiposOtroPagoRepository nominaTiposOtroPagoRepository;

    public ResponseEntity<?> obtenerTiposOtroPagoPorId(final Integer id) throws Exception {
        if (id == null) {
            throw new IllegalArgumentException("El ID del tipo otro Pago no puede ser null.");
        }

        try {
            Optional<NominaTiposOtroPagoEntity> resultTC = nominaTiposOtroPagoRepository.findById(id);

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

    public List<NominaTiposOtroPagoEntity> obtenerTiposOtroPago() throws Exception {
        try {
            return nominaTiposOtroPagoRepository.findAll();
        } catch (DataAccessException e) {
            log.error("Error al obtener tipo otroPago: {}", e.getMessage(), e);
            throw new DataRetrievalFailureException("Ocurrió un error al obtener la lista de tipos otroPago.", e);
        } catch (Exception e) {
            log.error("Error inesperado en el método obtenerTipoOtroPago: {}", e.getMessage(), e);
            throw new Exception("Ocurrió un error inesperado al obtener la lista de Tipo de otroPago.", e);
        }
    }

    public NominaTiposOtroPagoEntity guardarTiposOtroPago(final NominaTiposOtroPagoEntity request) throws Exception {
        try {
            if (request == null) {
                throw new IllegalArgumentException("El request no puede ser null.");
            }

            NominaTiposOtroPagoEntity tipoCt = nominaTiposOtroPagoRepository.findById(
                            request.getId() != null ? Math.toIntExact(request.getId()) : 0)
                    .orElse(new NominaTiposOtroPagoEntity());

            actualizarDatosTiposOtroPago(tipoCt, request);

            // Guardar y devolver la entidad actualizada
            return nominaTiposOtroPagoRepository.saveAndFlush(tipoCt);

        } catch (Exception e) {
            log.error("Error al guardar o actualizar Tipo de otroPago: {}", e.getMessage(), e);
            throw new Exception("Ocurrió un error inesperado al guardar o actualizar el Tipo de otroPago.", e);
        }
    }

    private void actualizarDatosTiposOtroPago(NominaTiposOtroPagoEntity tipoCT, NominaTiposOtroPagoEntity request) {
        tipoCT.setClave(request.getClave());
        tipoCT.setDescripcion(request.getDescripcion());
    }

    public boolean eliminarTiposOtroPagoPorId(final Integer id) {
        return nominaTiposOtroPagoRepository.findById(id)
                .map(tipoOtroPago -> {
                    nominaTiposOtroPagoRepository.delete(tipoOtroPago);
                    log.info("Tipo de otroPago con ID: " + id + " eliminado exitosamente.");
                    return true;
                })
                .orElseGet(() -> {
                    log.info("No se encontró el Tipo de otroPago con el ID: " + id);
                    return false;
                });
    }
}
