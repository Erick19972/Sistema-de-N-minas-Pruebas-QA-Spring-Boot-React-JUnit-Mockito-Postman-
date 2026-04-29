package rh.api.sistema.configuracion.nivel_maximo_estudios;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataRetrievalFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import rh.core.exception.ApiException;
import rh.core.persistence.model.NivelMaximoEstudiosEntity;
import rh.core.persistence.repository.NivelMaximoEstudiosRepository;

import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class NivelMaximoEstudiosService {

    @Autowired
    private NivelMaximoEstudiosRepository nivelMaximoEstudiosRepository;

    public List<NivelMaximoEstudiosEntity> obtenerListadoDeNivelMaximoEstudios() throws Exception {
        try{
            return nivelMaximoEstudiosRepository.findAll();
        } catch (DataAccessException e) {
            log.error("Error en la consulta del listado de niveles maximos de estudios: ", e.getMessage(), e);
            throw new DataRetrievalFailureException( "Error en la consulta del listado de niveles maximos de estudios", e);
        }
    }

    public ResponseEntity<?> obtenerNivelMaximoEstudiosPorCodigo(final String codigo) throws Exception {
        if(codigo == null)
            throw new IllegalArgumentException("Para la consulta de niveles maximos de estudios, el valor del código no puede ser nulo.");
        try{
            Optional<NivelMaximoEstudiosEntity> nivelMaximoEstudiosOpt = nivelMaximoEstudiosRepository.findById(codigo);
            NivelMaximoEstudiosEntity nivelMaximoEstudios = nivelMaximoEstudiosOpt.orElseThrow(() -> new ApiException("No hay registros para el Código: " + codigo));
            return ResponseEntity.ok(nivelMaximoEstudios);
        } catch (Exception e) {
            log.error("Ha ocurrido un error en la operación: ", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Ha ocurrido un error");
        }
    }

}
