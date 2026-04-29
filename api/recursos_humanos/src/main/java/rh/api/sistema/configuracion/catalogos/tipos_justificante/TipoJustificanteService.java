package rh.api.sistema.configuracion.catalogos.tipos_justificante;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import rh.core.persistence.model.CatTipoJustificanteEntity;
import rh.core.persistence.repository.CatTipoJustificanteRepository;

import java.util.List;

@Service
public class TipoJustificanteService {

    @Autowired
    CatTipoJustificanteRepository tipoJustificanteRepository;

    public List<CatTipoJustificanteEntity> getAllCatTipoJustificante(){
        return tipoJustificanteRepository.findByHabilitadoOrderByOrden(1);
    }


}
