package rh.api.sistema.configuracion.nomina_concepto_percepciones;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataRetrievalFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;
import rh.api.sistema.configuracion.fup.interfaces.EmpleadoFupDTO;
import rh.api.sistema.configuracion.fup.interfaces.EmpleadoFupProjection;
import rh.api.sistema.configuracion.nomina_concepto_percepciones.interfaces.PercepcionesTabuladorBaseConPlanDTO;
import rh.api.sistema.configuracion.nomina_concepto_percepciones.interfaces.PercepcionesTabuladorBaseConPlanProjection;
import rh.core.exception.ApiException;
import rh.core.persistence.model.NominaConceptoPercepcionesEntity;
import rh.core.persistence.repository.NominaConceptoPercepcionesRepository;

@Service
@Slf4j
public class NominaConceptoPercepcionesService {

    @Autowired
    private NominaConceptoPercepcionesRepository nominaConceptoPercepcionesRepository;

    public NominaConceptoPercepcionesEntity obtenerTiposPercecpionPorId(final Integer id) throws Exception {
        if (id == null) {
            throw new IllegalArgumentException("El ID del Concepto de percepcion no puede ser null.");
        }

        try {
            Optional<NominaConceptoPercepcionesEntity> resultTC = nominaConceptoPercepcionesRepository.findById(id);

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

    public List<NominaConceptoPercepcionesEntity> obtenerConceptoPercepciones() throws Exception {
        try {
            return nominaConceptoPercepcionesRepository.findAll();
        } catch (DataAccessException e) {
            log.error("Error al obtener Concepto de percepciones: {}", e.getMessage(), e);
            throw new DataRetrievalFailureException("Ocurrió un error al obtener la lista de Concepto de percepciones.", e);
        } catch (Exception e) {
            log.error("Error inesperado en el método obtenerConceptoPercepcion: {}", e.getMessage(), e);
            throw new Exception("Ocurrió un error inesperado al obtener la lista de Concepto de Percepciones.", e);
        }
    }

    public NominaConceptoPercepcionesEntity guardarConceptoPercepciones(final NominaConceptoPercepcionesEntity request) throws Exception {
        try {
            if (request == null) {
                throw new IllegalArgumentException("El request no puede ser null.");
            }

            NominaConceptoPercepcionesEntity tipoCt = nominaConceptoPercepcionesRepository.findById(
                            request.getId() != null ? Math.toIntExact(request.getId()) : 0)
                    .orElse(new NominaConceptoPercepcionesEntity());

            actualizarDatosConceptoPercepciones(tipoCt, request);

            // Guardar y devolver la entidad actualizada
            return nominaConceptoPercepcionesRepository.saveAndFlush(tipoCt);

        } catch (Exception e) {
            log.error("Error al guardar o actualizar Tipo de Percepción: {}", e.getMessage(), e);
            throw new Exception("Ocurrió un error inesperado al guardar o actualizar el Concepto de Percepción.", e);
        }
    }

    private void actualizarDatosConceptoPercepciones(NominaConceptoPercepcionesEntity conceptoP, NominaConceptoPercepcionesEntity request) {
        conceptoP.setEmpleadoId(request.getEmpleadoId());
        conceptoP.setClaveInterna(request.getClaveInterna());
        conceptoP.setClaveTipoPercepcion(request.getClaveTipoPercepcion());
        conceptoP.setConcepto(request.getConcepto());
        conceptoP.setMontoGravado(request.getMontoGravado());
        conceptoP.setMontoExento(request.getMontoExento());
        conceptoP.setTipoNominaId(request.getTipoNominaId());
        conceptoP.setTipoCalculoId(request.getTipoCalculoId());
    }

    public boolean eliminarConceptoPercepcionesPorId(final Integer id) {
        return nominaConceptoPercepcionesRepository.findById(id)
                .map(conceptoPercepcion -> {
                    nominaConceptoPercepcionesRepository.delete(conceptoPercepcion);
                    log.info("Concepto de Percepción con ID: " + id + " eliminado exitosamente.");
                    return true;
                })
                .orElseGet(() -> {
                    log.info("No se encontró el Concepto de Percepción con el ID: " + id);
                    return false;
                });
    }

    public List<PercepcionesTabuladorBaseConPlanDTO> listarPercepcionesPorFiltro(String cat_name, String cve_fed, String puesto_name)   {
        List<PercepcionesTabuladorBaseConPlanProjection> projections = nominaConceptoPercepcionesRepository.listarPercepcionesPorFiltro(cat_name,cve_fed,puesto_name);
        return projections.stream().map(projection -> {
            PercepcionesTabuladorBaseConPlanDTO dto = new PercepcionesTabuladorBaseConPlanDTO();
            dto.setPuesto(projection.getPuesto());
            dto.setClaveFederal(projection.getClaveFederal());
            dto.setCategoria(projection.getCategoria());
            dto.setMonto(projection.getMonto());
            dto.setDescripcion(projection.getDescripcion());
            dto.setPeriodicidad(projection.getPeriodicidad());
            dto.setTipo(projection.getTipo());
            dto.setFormulaDescripcion(projection.getFormulaDescripcion());
            dto.setGravaISR(projection.getGravaISR());
            dto.setCodigoEstatal(projection.getCodigoEstatal());
            dto.setCodigoFederal(projection.getCodigoFederal());
            return dto;
        }).collect(Collectors.toList());
    }


}
