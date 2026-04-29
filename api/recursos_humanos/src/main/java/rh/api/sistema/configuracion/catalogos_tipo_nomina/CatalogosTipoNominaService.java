package rh.api.sistema.configuracion.catalogos_tipo_nomina;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataRetrievalFailureException;
import org.springframework.stereotype.Service;
import rh.core.persistence.model.MotorNominaCategoriaCatEntity;
import rh.core.persistence.model.MotorNominaClaveFederalCatEntity;
import rh.core.persistence.model.MotorNominaPuestoCatEntity;
import rh.core.persistence.repository.MotorNominaCategoryRepository;
import rh.core.persistence.repository.MotorNominaClaveFederalRepository;
import rh.core.persistence.repository.MotorNominaPuestoRepository;

import java.util.List;

@Slf4j
@Service
public class CatalogosTipoNominaService {

    @Autowired
    private MotorNominaCategoryRepository catTipoCatRespository;

    @Autowired
    private MotorNominaClaveFederalRepository catTipoClaveFederalRespository;

    @Autowired
    private MotorNominaPuestoRepository catTipoPuestoRespository;

    public List<MotorNominaCategoriaCatEntity> obtenerCatTipoCategoria()throws Exception{
        try{
            return catTipoCatRespository.findAll();
        }catch (DataAccessException e){
            log.error("Error al obtener el catalogo tipo categoria: {}", e.getMessage(), e);
            throw new DataRetrievalFailureException("Ocurrio un error al obtener los catalogo tipo categoria.", e);
        }catch (Exception e){
            log.error("Error inesperado en el metodo obtener los catalogo tipo categoria: {}", e.getMessage(), e);
            throw new Exception("Ocurrio un error inesperado al obtener los catalogo tipo categoria", e);
        }
    }

    public List<MotorNominaClaveFederalCatEntity> obtenerCatTipoClaveFederal()throws Exception{
        try{
            return catTipoClaveFederalRespository.findAll();
        }catch (DataAccessException e){
            log.error("Error al obtener el catalogo tipo clave federal: {}", e.getMessage(), e);
            throw new DataRetrievalFailureException("Ocurrio un error al obtener los catalogo tipo clave federal.", e);
        }catch (Exception e){
            log.error("Error inesperado en el metodo obtener los catalogo tipo clave federal: {}", e.getMessage(), e);
            throw new Exception("Ocurrio un error inesperado al obtener los catalogo tipo clave federal", e);
        }
    }

    public List<MotorNominaPuestoCatEntity> obtenerCatTipoPuestos()throws Exception{
        try{
            return catTipoPuestoRespository.findAll();
        }catch (DataAccessException e){
            log.error("Error al obtener el catalogo tipo puestos: {}", e.getMessage(), e);
            throw new DataRetrievalFailureException("Ocurrio un error al obtener los catalogo tipo puestos.", e);
        }catch (Exception e){
            log.error("Error inesperado en el metodo obtener los catalogo tipo puestos: {}", e.getMessage(), e);
            throw new Exception("Ocurrio un error inesperado al obtener los catalogo tipo puestos", e);
        }
    }


}
