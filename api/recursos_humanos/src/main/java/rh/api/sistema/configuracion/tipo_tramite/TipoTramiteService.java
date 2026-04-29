package rh.api.sistema.configuracion.tipo_tramite;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import rh.core.persistence.model.TipoTramiteEntity;
import rh.core.persistence.repository.TipoTramiteRepository;

import java.util.List;

@Service
public class TipoTramiteService {
    @Autowired
    TipoTramiteRepository repository;

    public ResponseEntity<?> obtenerTiposTramite(){
        List<TipoTramiteEntity> lstTipoTramite = repository.findAll();
        return ResponseEntity.ok(lstTipoTramite);
    }

}
