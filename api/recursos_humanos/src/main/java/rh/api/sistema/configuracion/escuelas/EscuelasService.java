package rh.api.sistema.configuracion.escuelas;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataRetrievalFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;
import rh.core.exception.ApiException;
import rh.core.persistence.model.EscuelasEntity;
import rh.core.persistence.model.TipoEscuelaEntity;
import rh.core.persistence.repository.EscuelasRepository;
import rh.core.persistence.repository.TipoEscuelaRepository;

@Service
@Slf4j
public class EscuelasService {

    @Autowired
    private EscuelasRepository escuelasRepository;
    @Autowired
    private TipoEscuelaRepository tipoEscuelasRepository;

    public ResponseEntity<?> obtenerEscuelaPorId(final Integer idEscuela) {
        if (idEscuela == null) {
            throw new IllegalArgumentException("El ID del centro de trabajo no puede ser null.");
        }
        try {
            Optional<EscuelasEntity> resultC = escuelasRepository.findById(idEscuela);

            return ResponseEntity.ok(resultC.get());

        } catch (Exception e) {
            log.error("Ocurrió un error inesperado: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Ocurrió un error inesperado.");
        }
    }


    public List<EscuelasEntity> obtenerEscuelas() throws Exception {
        try {
            return escuelasRepository.findAll();
        } catch (DataAccessException e) {
            log.error("Error al obtener escuelas: {}", e.getMessage(), e);
            throw new DataRetrievalFailureException("Ocurrió un error al obtener la lista de escuelas.", e);
        } catch (Exception e) {
            log.error("Error inesperado en el método obtenerCentrosTrabajo: {}", e.getMessage(), e);
            throw new Exception("Ocurrió un error inesperado al obtener la lista de escuelas.", e);
        }
    }

    public EscuelasEntity guardarEscuela(final EscuelasEntity request) throws Exception {
        try {
            if (request == null) {
                throw new IllegalArgumentException("El request no puede ser null.");
            }

            EscuelasEntity escuela = escuelasRepository.findById(
                            request.getId() != null ? Math.toIntExact(request.getId()) : 0)
                    .orElse(new EscuelasEntity());

            actualizarDatosEscuela(escuela, request);

            return escuelasRepository.saveAndFlush(escuela);

        } catch (Exception e) {
            log.error("Error al guardar o actualizar escuela: {}", e.getMessage(), e);
            throw new Exception("Ocurrió un error inesperado al guardar o actualizar escuela.", e);
        }
    }

    private void actualizarDatosEscuela(EscuelasEntity escuela, EscuelasEntity request) {
        escuela.setNumeroAlumnos(request.getNumeroAlumnos());
        escuela.setNumeroGrupos(request.getNumeroGrupos());
        escuela.setNombreEscuela(request.getNombreEscuela());
        escuela.setServicioEducativo(request.getServicioEducativo());
        escuela.setEstatusEscuela(request.getEstatusEscuela());
        escuela.setNumeroRegionEducativa(request.getNumeroRegionEducativa());
        escuela.setNumeroZonaEscolar(request.getNumeroZonaEscolar());
        escuela.setClaveCtRegionEducativa(request.getClaveCtRegionEducativa());
        escuela.setClaveCtSupervision(request.getClaveCtSupervision());
        escuela.setNombreMunicipio(request.getNombreMunicipio());
        escuela.setNombreLocalidad(request.getNombreLocalidad());
        escuela.setSistemaCT(request.getSistemaCT());
        escuela.setIdTipoCentro(request.getIdTipoCentro());
        escuela.setSupervisionId(request.getSupervisionId());
        escuela.setTipoEscuelaId(request.getTipoEscuelaId());
    }

    public boolean eliminarEscuelaPorId(final Integer id) {
        return escuelasRepository.findById(id)
                .map(escuela -> {
                    escuelasRepository.delete(escuela);
                    log.info("Escuela con ID: " + id + " eliminada exitosamente.");
                    return true;
                })
                .orElseGet(() -> {
                    log.info("No se encontró Escuela con el ID: " + id);
                    return false;
                });
    }

    public ResponseEntity<?> obtenerEscuelaPorSupervisionId(final Integer id) {
        if (id == null) {
            throw new IllegalArgumentException("El ID del centro de trabajo no puede ser null.");
        }

        try {
            List<EscuelasEntity> resultC = escuelasRepository.findBySupervisionId(id);

            if (resultC.isEmpty()) {
                throw new ApiException(
                        "No se encontraron regiones para el obtenerEscuelaPorSupervisionId: " + id);
            }
            return ResponseEntity.ok(resultC);

        } catch (Exception e) {
            log.error("Ocurrió un error inesperado: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Ocurrió un error inesperado.");
        }
    }
    public List<TipoEscuelaEntity> obtenerTiposDeEscuelas() throws Exception {
        try {
            return tipoEscuelasRepository.findAll();
        } catch (DataAccessException e) {
            log.error("Error al obtener escuelas: {}", e.getMessage(), e);
            throw new DataRetrievalFailureException("Ocurrió un error al obtener la lista de escuelas.", e);
        } catch (Exception e) {
            log.error("Error inesperado en el método obtenerCentrosTrabajo: {}", e.getMessage(), e);
            throw new Exception("Ocurrió un error inesperado al obtener la lista de escuelas.", e);
        }
    }

}
