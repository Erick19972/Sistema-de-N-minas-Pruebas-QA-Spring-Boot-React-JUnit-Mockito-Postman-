package rh.api.sistema.configuracion.codigos_nombramientos;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import rh.core.persistence.model.CodigoNombramientoEntity;
import rh.core.persistence.repository.CodigoNombramientoRepository;

import java.util.List;

@Service
public class CodigoNombramientoService {
    
    @Autowired
    private CodigoNombramientoRepository codigoNombramientoRepository;

    @Autowired
    private CodigoNombramientoFactory codigoNombramientoFactory;

    
    public List<CodigoNombramiento> obtenerLista() {

        List<CodigoNombramientoEntity> entityList = codigoNombramientoRepository.findAll();
        return codigoNombramientoFactory.convertir(entityList);
    }

}
