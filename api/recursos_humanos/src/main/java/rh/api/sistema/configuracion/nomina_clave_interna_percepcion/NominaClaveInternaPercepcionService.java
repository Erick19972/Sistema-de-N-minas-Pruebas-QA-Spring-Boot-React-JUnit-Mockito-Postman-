package rh.api.sistema.configuracion.nomina_clave_interna_percepcion;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataRetrievalFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;
import rh.core.exception.ApiException;
import rh.core.persistence.model.NominaClaveInternaPercepcionEntity;
import rh.core.persistence.repository.NominaClaveInternaPercepcionRepository;

@Service
@Slf4j
public class NominaClaveInternaPercepcionService {

    @Autowired
    private NominaClaveInternaPercepcionRepository nominaClaveInternaPercepcionRepository;

    public NominaClaveInternaPercepcionEntity obtenerTiposPercecpionPorId(final Integer id) throws Exception {
        if (id == null) {
            throw new IllegalArgumentException("El ID de la Clave Interna no puede ser null.");
        }

        try {
            Optional<NominaClaveInternaPercepcionEntity> resultTC = nominaClaveInternaPercepcionRepository.findById(id);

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

    public List<NominaClaveInternaPercepcionEntity> obtenerClaveInternaPercepcion() throws Exception {
        try {
            return nominaClaveInternaPercepcionRepository.findAll();
        } catch (DataAccessException e) {
            log.error("Error al obtener Claves Internas: {}", e.getMessage(), e);
            throw new DataRetrievalFailureException("Ocurrió un error al obtener la lista de tipos Claves Internas.", e);
        } catch (Exception e) {
            log.error("Error inesperado en el método obtenerClaveInternaPercepcion: {}", e.getMessage(), e);
            throw new Exception("Ocurrió un error inesperado al obtener la lista de la Clave Interna de Percepción.", e);
        }
    }

    public NominaClaveInternaPercepcionEntity guardarClaveInternaPercepcion(final NominaClaveInternaPercepcionEntity request) throws Exception {
        try {
            if (request == null) {
                throw new IllegalArgumentException("El request no puede ser null.");
            }

            NominaClaveInternaPercepcionEntity tipoCt = nominaClaveInternaPercepcionRepository.findById(
                            request.getId() != null ? Math.toIntExact(request.getId()) : 0)
                    .orElse(new NominaClaveInternaPercepcionEntity());

            actualizarDatosClaveInternaPercepcion(tipoCt, request);

            // Guardar y devolver la entidad actualizada
            return nominaClaveInternaPercepcionRepository.saveAndFlush(tipoCt);

        } catch (Exception e) {
            log.error("Error al guardar o actualizar Clave Interna de Percepción: {}", e.getMessage(), e);
            throw new Exception("Ocurrió un error inesperado al guardar o actualizar la Clave Interna de Percepción.", e);
        }
    }

    private void actualizarDatosClaveInternaPercepcion(NominaClaveInternaPercepcionEntity tipoCT, NominaClaveInternaPercepcionEntity request) {
        tipoCT.setClave_interna(request.getClave_interna());
        tipoCT.setDescripcion(request.getDescripcion());
    }

    public boolean eliminarClaveInternaPercepcionPorId(final Integer id) {
        return nominaClaveInternaPercepcionRepository.findById(id)
                .map(tipoPercepcion -> {
                    nominaClaveInternaPercepcionRepository.delete(tipoPercepcion);
                    log.info("Clave Interna de Percepción con ID: " + id + " eliminado exitosamente.");
                    return true;
                })
                .orElseGet(() -> {
                    log.info("No se encontró la Clave Interna con el ID: " + id);
                    return false;
                });
    }
}
