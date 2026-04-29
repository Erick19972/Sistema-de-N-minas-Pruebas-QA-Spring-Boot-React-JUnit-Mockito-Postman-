package rh.api.sistema.configuracion.tipo_escuela;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataRetrievalFailureException;
import org.springframework.stereotype.Service;
import rh.core.persistence.model.TipoEscuelaEntity;
import rh.core.persistence.repository.TipoEscuelaRepository;

import java.util.List;

@Slf4j
@Service
public class TipoEscuelaService {

    @Autowired
    TipoEscuelaRepository tipoEscuelaRepository;

    public List<TipoEscuelaEntity> obtenerListaTipoEscuelas() throws Exception{
        try{
            return tipoEscuelaRepository.findAll();
        }catch (DataAccessException e) {
            log.error("Error al obtener la lista de tipo de escuelas: {}" ,e.getMessage(),e);
            throw new DataRetrievalFailureException("Ocurrio un error al obtener la lista de tipo de escuelas. ", e);
        }catch (Exception e){
            log.error("Error inesperado en el metodo obtenerListaTipoEscuelas: {}" , e.getMessage(), e);
            throw new Exception("Ocurrio un error inesperado al obtener la lista de Tipos de escuela ", e);
        }
    }

}
