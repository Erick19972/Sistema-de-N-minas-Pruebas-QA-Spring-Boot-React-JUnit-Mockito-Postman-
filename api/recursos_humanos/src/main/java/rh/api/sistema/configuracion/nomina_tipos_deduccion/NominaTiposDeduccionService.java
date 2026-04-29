package rh.api.sistema.configuracion.nomina_tipos_deduccion;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataRetrievalFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;
import rh.core.exception.ApiException;
import rh.core.persistence.model.NominaTiposDeduccionEntity;
import rh.core.persistence.repository.NominaTiposDeduccionRepository;

@Service
@Slf4j
public class NominaTiposDeduccionService {

    @Autowired
    private NominaTiposDeduccionRepository nominaTiposDeduccionRepository;

    public NominaTiposDeduccionEntity obtenerTiposPercecpionPorId(final Integer id) throws Exception {
        if (id == null) {
            throw new IllegalArgumentException("El ID del tipo deduccion no puede ser null.");
        }

        try {
            Optional<NominaTiposDeduccionEntity> resultTC = nominaTiposDeduccionRepository.findById(id);

            return resultTC.orElseThrow(() -> {
                log.error("No se encontraron datos para el ID: {}", id);
                return new ApiException(String.valueOf(HttpStatus.NOT_FOUND), "No se encontraron datos para el ID: " + id);
            });

        } catch (DataAccessException e) {
            log.error("Error al acceder a la base de datos: {}", e.getMessage(), e);
            throw new Exception("Ocurrió un error al acceder a la base de datos.", e);
        } catch (Exception e) {
            log.error("Ocurrió un error inesperado: {}", e.getMessage(), e);
            throw new Exception("Ocurrió un error inesperado.", e);
        }
    }

    public List<NominaTiposDeduccionEntity> obtenerTiposDeduccion() throws Exception {
        try {
            return nominaTiposDeduccionRepository.findAll();
        } catch (DataAccessException e) {
            log.error("Error al obtener centros de trabajo: {}", e.getMessage(), e);
            throw new DataRetrievalFailureException("Ocurrió un error al obtener la lista de tipos centros de trabajo.", e);
        } catch (Exception e) {
            log.error("Error inesperado en el método obtenerTipoDeduccion: {}", e.getMessage(), e);
            throw new Exception("Ocurrió un error inesperado al obtener la lista de Tipo de Percepción.", e);
        }
    }

    public NominaTiposDeduccionEntity guardarTiposDeduccion(final NominaTiposDeduccionEntity request) throws Exception {
        try {
            if (request == null) {
                throw new IllegalArgumentException("El request no puede ser null.");
            }

            NominaTiposDeduccionEntity tipoCt = nominaTiposDeduccionRepository.findById(
                            request.getId() != null ? Math.toIntExact(request.getId()) : 0)
                    .orElse(new NominaTiposDeduccionEntity());

            actualizarDatosTiposDeduccion(tipoCt, request);

            // Guardar y devolver la entidad actualizada
            return nominaTiposDeduccionRepository.saveAndFlush(tipoCt);

        } catch (Exception e) {
            log.error("Error al guardar o actualizar Tipo de Deducción: {}", e.getMessage(), e);
            throw new Exception("Ocurrió un error inesperado al guardar o actualizar el Tipo de Deducción.", e);
        }
    }

    private void actualizarDatosTiposDeduccion(NominaTiposDeduccionEntity tipoCT, NominaTiposDeduccionEntity request) {
        tipoCT.setClave(request.getClave());
        tipoCT.setDescripcion(request.getDescripcion());
    }

    public boolean eliminarTiposDeduccionPorId(final Integer id) {
        return nominaTiposDeduccionRepository.findById(id)
                .map(tipoDeduccion -> {
                    nominaTiposDeduccionRepository.delete(tipoDeduccion);
                    log.info("Tipo de Deducción con ID: " + id + " eliminado exitosamente.");
                    return true;
                })
                .orElseGet(() -> {
                    log.info("No se encontró el Tipo de Deducción con el ID: " + id);
                    return false;
                });
    }
}
