package rh.api.sistema.configuracion.genero;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataRetrievalFailureException;
import org.springframework.stereotype.Service;
import rh.core.persistence.model.GeneroEntity;
import rh.core.persistence.repository.GeneroRepository;

import java.util.List;

@Service
@Slf4j
public class GeneroService {

    @Autowired
    private GeneroRepository generoRepository;

    public List<GeneroEntity> obtenerGeneros()throws Exception{
        try{
            return generoRepository.findAll();
        }catch (DataAccessException e){
            log.error("Error al obtener lista de generos {}", e.getMessage(), e);
            throw new DataRetrievalFailureException("Ocurrio un error al obtener la lista de generos");
        }catch (Exception e){
            log.error("Error inesperado en el metodo obtenerGeneros {}", e.getMessage(), e);
            throw new Exception("Ocurrio un error inesperado al obtener la lista de Generos", e);
        }
    }

}
