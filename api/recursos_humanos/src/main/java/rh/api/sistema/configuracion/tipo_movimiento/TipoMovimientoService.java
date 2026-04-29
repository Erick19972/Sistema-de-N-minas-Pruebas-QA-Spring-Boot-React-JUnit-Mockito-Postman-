package rh.api.sistema.configuracion.tipo_movimiento;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataRetrievalFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rh.core.persistence.model.TipoMovimientoEntity;
import rh.core.persistence.repository.TipoMovimientoRepository;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class TipoMovimientoService {

    @Autowired
    private TipoMovimientoRepository tipoMovimientoRepository;

    public TipoMovimientoEntity guardarTipoMovimiento(final TipoMovimientoEntity request) throws Exception{
        try{
            if(request == null){
                throw new IllegalArgumentException("El request no puede ser null.");
            } else if (tipoMovimientoRepository.findById(request.getIdTipoMovimiento()).isEmpty()) {
                return tipoMovimientoRepository.save(request);
            }else{
                throw new Exception("El tipo de movimiento que se quiere ingresar ya existe");
            }
        }catch (Exception e){
            log.error("Error al guardar un tipo de movimientos: {}", e.getMessage(), e);
            throw new Exception("Ocurrio un error inesperado al guardar tipo de movimiento", e);
        }
    }

    public List<TipoMovimientoEntity> obtenerTiposMovmientos()throws Exception{
        try{
            return tipoMovimientoRepository.findAll();
        }catch (DataAccessException e){
            log.error("Error al obtener los tipos de movimientos: {}", e.getMessage(), e);
            throw new DataRetrievalFailureException("Ocurrio un error al obtener la lista de tipos de movimientos.", e);
        }catch (Exception e){
            log.error("Error inesperado en el metodo obtenerTiposMovimientos: {}", e.getMessage(), e);
            throw new Exception("Ocurrio un error inesperado al obtener la lista de tipos de movimientos", e);
        }
    }

    public ResponseEntity<?> obtenerTipoMovimiento(final String id)throws Exception{
        try{
            Optional<TipoMovimientoEntity> resulT = tipoMovimientoRepository.findById(id);

            return ResponseEntity.ok(resulT.get());

        }catch (Exception e){
            log.error("Error inesperado en el metodo obtenerTipoMovimiento: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Ocurrio un error inesperado.");
        }
    }

    @Transactional
    public TipoMovimientoEntity actualizarTipoMovimiento(final TipoMovimientoEntity request) throws Exception{
        try{
            if(request == null){
                throw new IllegalArgumentException("El request no puede ser null");
            }
            Optional<TipoMovimientoEntity> tipoMovimiento = tipoMovimientoRepository.findById(request.getIdTipoMovimiento());

            if (tipoMovimiento.isEmpty()){
                throw new Exception("Error al actualizar el Tipo de Movimiento id no valido");
            }else{
                TipoMovimientoEntity response = tipoMovimiento.get();
                actualizarDatosTipoMovimiento(response, request);
                return tipoMovimientoRepository.saveAndFlush(response);
            }
        }catch (Exception e){
            log.error("Error inesperado en el metodo actualizarTipoMovimiento");
            throw new Exception("Ocurrio un error inesperado al actualizar el tipo de movimieto", e);
        }
    }


    @Transactional
    public ResponseEntity<?> elimiarTipoMovimiento(final String id){
        TipoMovimientoResponse response = new TipoMovimientoResponse();
        try{
            Optional<TipoMovimientoEntity> tipoMovimiento = tipoMovimientoRepository.findById(id);

            if(tipoMovimiento.isEmpty()){
                response.setMensaje("No se encontro el tipo de movimiento a elminar");
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(response);
            }else {
                tipoMovimientoRepository.delete(tipoMovimiento.get());
                response.setMensaje("Tipo de movimiento eliminado");
                return ResponseEntity.ok(response);
            }
        }catch (Exception e){
            log.error("Ocurrio un error inesperado al eliminar el tipo de movimiento: {}", e.getMessage(), e);
            response.setMensaje("Ocurrio un error al eliminar el tipo de movimiento");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(response);
        }
    }

    public void actualizarDatosTipoMovimiento(TipoMovimientoEntity tipoMovimiento, TipoMovimientoEntity request){
        tipoMovimiento.setDescripcionLarga(request.getDescripcionLarga());
        tipoMovimiento.setDescripcionCorta(request.getDescripcionCorta());
        tipoMovimiento.setDocumentacion(request.getDocumentacion());
    }
}
