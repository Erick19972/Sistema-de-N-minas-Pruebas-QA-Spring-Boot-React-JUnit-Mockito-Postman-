package rh.api.sistema.configuracion.evaluacion;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataRetrievalFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import rh.core.exception.ApiException;
import rh.core.persistence.model.EvaluacionEntity;
import rh.core.persistence.repository.EvaluacionRepository;

import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class EvaluacionService {

    @Autowired
    private EvaluacionRepository evaluacionRepository;

    public List<EvaluacionEntity> obtenerListadoEvaluaciones() throws Exception{
        try{
            return evaluacionRepository.findAll();
        } catch (DataAccessException e) {
            log.error("Error en la consulta del listado de niveles maximos de estudios: ", e.getMessage(), e);
            throw new DataRetrievalFailureException( "Error en la consulta del listado de evaluaciones", e);
        }
    }

    public ResponseEntity<?> obtenerEvaluacionPorId (final Long id) throws Exception {
        if (id == null)
            throw new IllegalArgumentException("Para la consulta de evaluaciones, el valor del Id no puede ser nulo.");
        try {
            Optional<EvaluacionEntity> evaluacionEntityOpt = evaluacionRepository.findById(id);
            EvaluacionEntity evaluacionEntity = evaluacionEntityOpt.orElseThrow(() -> new ApiException("No hay registros para el Id: " + id));
            return ResponseEntity.ok(evaluacionEntity);
        } catch (Exception e){
            log.error("Ha ocurrido un error en la operación: ", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Ha ocurrido un error");
        }
    }

}
