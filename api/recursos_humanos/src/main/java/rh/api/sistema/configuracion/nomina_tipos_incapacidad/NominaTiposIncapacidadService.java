package rh.api.sistema.configuracion.nomina_tipos_incapacidad;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataRetrievalFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;
import rh.core.exception.ApiException;
import rh.core.persistence.model.NominaTiposIncapacidadEntity;
import rh.core.persistence.repository.NominaTiposIncapacidadRepository;

@Service
@Slf4j
public class NominaTiposIncapacidadService {

    @Autowired
    private NominaTiposIncapacidadRepository nominaTiposIncapacidadRepository;

    public NominaTiposIncapacidadEntity obtenerTiposIncapacidadPorId(final Integer id) throws Exception {
        if (id == null) {
            throw new IllegalArgumentException("El ID del tipo incapacidad no puede ser null.");
        }

        try {
            Optional<NominaTiposIncapacidadEntity> resultTC = nominaTiposIncapacidadRepository.findById(id);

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

    public List<NominaTiposIncapacidadEntity> obtenerTiposIncapacidad() throws Exception {
        try {
            return nominaTiposIncapacidadRepository.findAll();
        } catch (DataAccessException e) {
            log.error("Error al obtener tipo Incapacidad: {}", e.getMessage(), e);
            throw new DataRetrievalFailureException("Ocurrió un error al obtener la lista de tipos incapacidad.", e);
        } catch (Exception e) {
            log.error("Error inesperado en el método obtenerTipoIncapacidad: {}", e.getMessage(), e);
            throw new Exception("Ocurrió un error inesperado al obtener la lista de tipo de incapacidad.", e);
        }
    }

    public NominaTiposIncapacidadEntity guardarTiposIncapacidad(final NominaTiposIncapacidadEntity request) throws Exception {
        try {
            if (request == null) {
                throw new IllegalArgumentException("El request no puede ser null.");
            }

            NominaTiposIncapacidadEntity tipoCt = nominaTiposIncapacidadRepository.findById(
                            request.getId() != null ? Math.toIntExact(request.getId()) : 0)
                    .orElse(new NominaTiposIncapacidadEntity());

            actualizarDatosTiposIncapacidad(tipoCt, request);

            // Guardar y devolver la entidad actualizada
            return nominaTiposIncapacidadRepository.saveAndFlush(tipoCt);

        } catch (Exception e) {
            log.error("Error al guardar o actualizar Tipo de Incapacidad: {}", e.getMessage(), e);
            throw new Exception("Ocurrió un error inesperado al guardar o actualizar el Tipo de Incapacidad.", e);
        }
    }

    private void actualizarDatosTiposIncapacidad(NominaTiposIncapacidadEntity tipoCT, NominaTiposIncapacidadEntity request) {
        tipoCT.setClave(request.getClave());
        tipoCT.setDescripcion(request.getDescripcion());
    }

    public boolean eliminarTiposIncapacidadPorId(final Integer id) {
        return nominaTiposIncapacidadRepository.findById(id)
                .map(tipoIncapacidad -> {
                    nominaTiposIncapacidadRepository.delete(tipoIncapacidad);
                    log.info("Tipo de Incapacidad con ID: " + id + " eliminado exitosamente.");
                    return true;
                })
                .orElseGet(() -> {
                    log.info("No se encontró el Tipo de Incapacidad con el ID: " + id);
                    return false;
                });
    }
}
