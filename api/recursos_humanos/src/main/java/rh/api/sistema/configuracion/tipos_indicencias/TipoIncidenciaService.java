package rh.api.sistema.configuracion.tipos_indicencias;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import rh.core.persistence.model.TipoIncidenciaEntity;
import rh.core.persistence.repository.TipoIncidenciaRepository;

@Service
public class TipoIncidenciaService {


    @Autowired
    private TipoIncidenciaRepository tipoIncidenciaRepository;

    public Integer agregartTipoIncidencia(AgregarTipoIncidencia agregarTipoIncidencia) {

        String clave = agregarTipoIncidencia.getClave();
        String descripcion = agregarTipoIncidencia.getDescripcion();


        TipoIncidenciaEntity tipoIncidenciaEntity = new TipoIncidenciaEntity();
        tipoIncidenciaEntity.setClave(clave);
        tipoIncidenciaEntity.setDescripcion(descripcion);

        tipoIncidenciaRepository.save(tipoIncidenciaEntity);

        return tipoIncidenciaEntity.getIdTipoIncidencia();
    }
}
