package rh.api.sistema.configuracion.motivos_movimiento;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataRetrievalFailureException;
import org.springframework.stereotype.Service;
import rh.core.persistence.model.MotivosMovimientoEntity;
import rh.core.persistence.repository.MotivosMovimientoRepository;

import java.util.List;

@Slf4j
@Service
public class MotivosMovimientoService {

    @Autowired
    private MotivosMovimientoRepository motivosMovimientoRepository;

    public List<MotivosMovimientoEntity> obtenerListaMotivosMovimiento() throws Exception{
        try{
            return motivosMovimientoRepository.findAll();
        }catch (DataAccessException e){
            log.error("Error al obtener los motivos de movimientos: {}", e.getMessage(), e);
            throw new DataRetrievalFailureException("Ocurrio un error al obtener la lista de motivos de movimiento.", e);
        }catch (Exception e){
            log.error("Error inesperado en el metodo ObtensListaMotivosmovimiento: {}", e.getMessage(), e);
            throw new Exception("ocurrio un errror inesperado al obtener la lista de motivos de movimiento ", e);
        }
    }

    public List<MotivosMovimientoEntity> obtenerListaMotivosMovimientoPorTipo( String tipoMovId )throws Exception{
        try{
            return motivosMovimientoRepository.findByTipoMotivo(tipoMovId);
        }catch (DataAccessException e){
            log.error("Error al obtener los motivos de movimientos: {}", e.getMessage(), e);
            throw new DataRetrievalFailureException("Ocurrio un error al obtener la lista de motivos de movimiento.", e);
        }catch (Exception e){
            log.error("Error inesperado en el metodo ObtensListaMotivosmovimiento: {}", e.getMessage(), e);
            throw new Exception("ocurrio un errror inesperado al obtener la lista de motivos de movimiento ", e);
        }
    }
}
