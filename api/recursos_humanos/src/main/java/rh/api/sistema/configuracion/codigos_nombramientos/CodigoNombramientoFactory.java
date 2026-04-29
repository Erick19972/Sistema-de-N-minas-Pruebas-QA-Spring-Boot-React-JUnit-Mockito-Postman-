package rh.api.sistema.configuracion.codigos_nombramientos;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import rh.core.persistence.model.CodigoNombramientoEntity;

@Component
public class CodigoNombramientoFactory {
    

    public CodigoNombramiento convertir(CodigoNombramientoEntity entity) {

        Integer idCodigoNombramiento = entity.getIdCodigoNombramiento();
        String codigo = entity.getCodigo();
        String descripcion = entity.getDescripcion();

        CodigoNombramiento codigoNombramiento  =new CodigoNombramiento();
        codigoNombramiento.setIdCodigoNombramiento(idCodigoNombramiento);
        codigoNombramiento.setCodigo(codigo);
        codigoNombramiento.setDescripcion(descripcion);

        return codigoNombramiento;
    }

    public List<CodigoNombramiento> convertir(List<CodigoNombramientoEntity> entityList) {

        List<CodigoNombramiento> resultado =  new ArrayList<>();

        for(CodigoNombramientoEntity entity: entityList) {
            CodigoNombramiento codigoNombramiento = convertir(entity);
            resultado.add(codigoNombramiento);
        }

        return resultado;

    }
}
