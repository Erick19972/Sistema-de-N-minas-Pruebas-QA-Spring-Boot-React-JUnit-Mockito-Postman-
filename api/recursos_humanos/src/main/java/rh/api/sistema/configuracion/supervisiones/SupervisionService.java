package rh.api.sistema.configuracion.supervisiones;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;
import rh.core.exception.ApiException;
import rh.core.persistence.model.SupervisionEntity;
import rh.core.persistence.repository.SupervisionRepository;

@Service
@Slf4j
public class SupervisionService {

    @Autowired
    private SupervisionRepository supervisionRepository;

    public List<SupervisionEntity> obtenerListadoDeSupervisiones() throws Exception {
        try {
            return (List<SupervisionEntity>) supervisionRepository.findAll();
        } catch (Exception e) {
            log.error("Error en la consulta del listado de superviciones: ", e.getMessage(), e);
            throw new Exception("Error en la consulta del listado de superviciones", e);
        }
    }

    public ResponseEntity<?> obtenerSupervisionPorId(Long id) throws Exception {
        if (id == null)
            throw new IllegalArgumentException("Para la consulta de superviciones, el valor del id no puede ser nulo.");
        try {
            Optional<SupervisionEntity> supervisionOpt = supervisionRepository.findById(id);
            SupervisionEntity supervision = supervisionOpt
                    .orElseThrow(() -> new ApiException("No hay registros para el Id: " + id));
            return ResponseEntity.ok(supervision);
        } catch (Exception e) {
            log.error("Ha ocurrido un error en la operación: ", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Ha ocurrido un error");
        }
    }

    public void guardarSupervision(SupervisionEntity supervisionEntity) throws Exception {
        try {
            supervisionRepository.save(supervisionEntity);
        } catch (Exception e) {
            log.error("Error en el guardado de la supervision: ", e.getMessage(), e);
            throw new Exception("Error en el guardado de la supervision", e);
        }
    }

    public ResponseEntity<?> obtenerSupervisionPorRegionId(Long id) throws Exception {
        if (id == null)
            throw new IllegalArgumentException("Para la consulta de superviciones, el valor del id no puede ser nulo.");
        try {
            List<SupervisionEntity> supervisiones = supervisionRepository.findByIdRegion(id);
            if (supervisiones.isEmpty()) {
                throw new ApiException(
                        "No se encontraron regiones para el oficinasCentralesId: " + id);
            }
            return ResponseEntity.ok(supervisiones);
        } catch (Exception e) {
            log.error("Ha ocurrido un error en la operación: ", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Ha ocurrido un error");
        }
    }
}
