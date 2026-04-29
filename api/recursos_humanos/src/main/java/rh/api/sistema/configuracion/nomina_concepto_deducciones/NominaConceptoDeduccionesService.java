package rh.api.sistema.configuracion.nomina_concepto_deducciones;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataRetrievalFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;
import rh.core.exception.ApiException;
import rh.core.persistence.model.NominaConceptoDeduccionesEntity;
import rh.core.persistence.repository.NominaConceptoDeduccionesRepository;

@Service
@Slf4j
public class NominaConceptoDeduccionesService {

    @Autowired
    private NominaConceptoDeduccionesRepository nominaConceptoDeduccionesRepository;

    public NominaConceptoDeduccionesEntity obtenerTiposPercecpionPorId(final Integer id) throws Exception {
        if (id == null) {
            throw new IllegalArgumentException("El ID del Concepto de Deducción no puede ser null.");
        }

        try {
            Optional<NominaConceptoDeduccionesEntity> resultTC = nominaConceptoDeduccionesRepository.findById(id);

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

    public List<NominaConceptoDeduccionesEntity> obtenerConceptoDeducciones() throws Exception {
        try {
            return nominaConceptoDeduccionesRepository.findAll();
        } catch (DataAccessException e) {
            log.error("Error al obtener Concepto de deducciones: {}", e.getMessage(), e);
            throw new DataRetrievalFailureException("Ocurrió un error al obtener la lista de Concepto de deducciones.", e);
        } catch (Exception e) {
            log.error("Error inesperado en el método obtenerConceptoDeduccion: {}", e.getMessage(), e);
            throw new Exception("Ocurrió un error inesperado al obtener la lista de Concepto de Deducciones.", e);
        }
    }

    public NominaConceptoDeduccionesEntity guardarConceptoDeducciones(final NominaConceptoDeduccionesEntity request) throws Exception {
        try {
            if (request == null) {
                throw new IllegalArgumentException("El request no puede ser null.");
            }

            NominaConceptoDeduccionesEntity tipoCt = nominaConceptoDeduccionesRepository.findById(
                            request.getId() != null ? Math.toIntExact(request.getId()) : 0)
                    .orElse(new NominaConceptoDeduccionesEntity());

            actualizarDatosConceptoDeducciones(tipoCt, request);

            // Guardar y devolver la entidad actualizada
            return nominaConceptoDeduccionesRepository.saveAndFlush(tipoCt);

        } catch (Exception e) {
            log.error("Error al guardar o actualizar Tipo de Deducción: {}", e.getMessage(), e);
            throw new Exception("Ocurrió un error inesperado al guardar o actualizar el Concepto de Deducción.", e);
        }
    }

    private void actualizarDatosConceptoDeducciones(NominaConceptoDeduccionesEntity conceptoP, NominaConceptoDeduccionesEntity request) {
        conceptoP.setEmpleadoId(request.getEmpleadoId());
        conceptoP.setClaveInterna(request.getClaveInterna());
        conceptoP.setClaveTipoDeduccion(request.getClaveTipoDeduccion());
        conceptoP.setConcepto(request.getConcepto());
        conceptoP.setMonto(request.getMonto());
        conceptoP.setTipoNominaId(request.getTipoNominaId());
        conceptoP.setTipoCalculoId(request.getTipoCalculoId());
    }

    public boolean eliminarConceptoDeduccionesPorId(final Integer id) {
        return nominaConceptoDeduccionesRepository.findById(id)
                .map(conceptoDeduccion -> {
                    nominaConceptoDeduccionesRepository.delete(conceptoDeduccion);
                    log.info("Concepto de Deducción con ID: " + id + " eliminado exitosamente.");
                    return true;
                })
                .orElseGet(() -> {
                    log.info("No se encontró el Concepto de Deducción con el ID: " + id);
                    return false;
                });
    }
}
