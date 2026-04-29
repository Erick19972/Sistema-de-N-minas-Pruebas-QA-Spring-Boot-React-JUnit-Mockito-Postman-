package rh.api.sistema.configuracion.catalogos.parametros_sistema;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataRetrievalFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;
import rh.core.exception.ApiException;
import rh.core.persistence.model.ParametrosSistemaEntity;
import rh.core.persistence.repository.ParametrosSistemaRepository;

@Service
@Slf4j
public class ParametrosSistemaService {

    @Autowired
    private ParametrosSistemaRepository parametrosSistemaRepository;

    public ParametrosSistemaEntity obtenerParametroSistemaPorId(final Integer idParametro) throws Exception {
        if (idParametro == null) {
            throw new IllegalArgumentException("El ID del parámetro no puede ser null.");
        }
        try {
            Optional<ParametrosSistemaEntity> opt = parametrosSistemaRepository.findById(idParametro);
            return opt.orElseThrow(() -> {
                log.error("No se encontraron datos para el ID: {}", idParametro);
                return new ApiException(
                        String.valueOf(HttpStatus.NOT_FOUND),
                        "No se encontraron datos para el ID: " + idParametro
                );
            });
        } catch (DataAccessException dae) {
            log.error("Error al acceder a la base de datos: {}", dae.getMessage(), dae);
            throw new Exception("Ocurrió un error al acceder a la base de datos.", dae);
        } catch (Exception e) {
            log.error("Ocurrió un error inesperado: {}", e.getMessage(), e);
            throw new Exception("Ocurrió un error inesperado.", e);
        }
    }

    public List<ParametrosSistemaEntity> obtenerParametrosSistema() throws Exception {
        try {
            return parametrosSistemaRepository.findAll();
        } catch (DataAccessException dae) {
            log.error("Error al obtener parámetros de sistema: {}", dae.getMessage(), dae);
            throw new DataRetrievalFailureException(
                    "Ocurrió un error al obtener la lista de parámetros de sistema.", dae
            );
        } catch (Exception e) {
            log.error("Error inesperado en obtenerParametrosSistema: {}", e.getMessage(), e);
            throw new Exception("Ocurrió un error inesperado al obtener la lista de parámetros.", e);
        }
    }

    public ParametrosSistemaEntity guardarParametroSistema(ParametrosSistemaEntity req) throws Exception {
        if (req == null) {
            throw new IllegalArgumentException("El request no puede ser null.");
        }
        try {
            ParametrosSistemaEntity saved = parametrosSistemaRepository.saveAndFlush(req);
            log.info("Parámetro creado con ID {}", saved.getId());
            return saved;
        } catch (DataAccessException dae) {
            log.error("Error al guardar parámetro: {}", dae.getMessage(), dae);
            throw new Exception("Ocurrió un error al guardar el parámetro.", dae);
        }
    }

    /**
     * Actualiza un parámetro existente.
     */
    public ParametrosSistemaEntity actualizarParametroSistema(ParametrosSistemaEntity req) throws Exception {
        if (req == null || req.getId() == null) {
            throw new IllegalArgumentException("El ID es requerido para actualizar.");
        }
        try {
            ParametrosSistemaEntity existing = parametrosSistemaRepository.findById(req.getId())
                    .orElseThrow(() -> {
                        log.error("No existe parámetro con ID {}", req.getId());
                        return new ApiException(
                                String.valueOf(HttpStatus.NOT_FOUND),
                                "Parámetro no encontrado con ID " + req.getId()
                        );
                    });
            // Actualiza campos
            actualizarDatosParametroSistema(existing, req);
            ParametrosSistemaEntity updated = parametrosSistemaRepository.saveAndFlush(existing);
            log.info("Parámetro con ID {} actualizado", updated.getId());
            return updated;
        } catch (DataAccessException dae) {
            log.error("Error al actualizar parámetro: {}", dae.getMessage(), dae);
            throw new Exception("Ocurrió un error al actualizar el parámetro.", dae);
        }
    }

    /**
     * Helper para copiar los campos editables.
     */
    private void actualizarDatosParametroSistema(ParametrosSistemaEntity existing,
                                                 ParametrosSistemaEntity request) {
        existing.setPantalla(request.getPantalla());
        existing.setNombre_parametro(request.getNombre_parametro());
        existing.setValor_parametro(request.getValor_parametro());
    }

    public boolean eliminarParametroSistemaPorId(final Integer id) {
        return parametrosSistemaRepository.findById(id)
                .map(entity -> {
                    parametrosSistemaRepository.delete(entity);
                    log.info("Parámetro de sistema con ID {} eliminado exitosamente.", id);
                    return true;
                })
                .orElseGet(() -> {
                    log.info("No se encontró parámetro de sistema con ID {}.", id);
                    return false;
                });
    }
}
