package rh.api.sistema.configuracion.tipo_nomina;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataRetrievalFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rh.core.persistence.model.TipoNominaEntity;
import rh.core.persistence.repository.TipoNominaRepository;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class TipoNominaService {


    @Autowired
    private TipoNominaRepository tipoNominaRepository;


/* 
    public TipoNominaEntity guardarTipoNomina(final TipoNominaEntity request) throws Exception{
        try{
            if(request == null){
                throw new IllegalArgumentException("El request no puede ser null.");
            } else if (tipoNominaRepository.findByTipoNomina(request.getTipoNomina()).isEmpty()) {
                return tipoNominaRepository.save(request);
            }else{
                throw new Exception("El tipo de nomina que se quiere ingresar ya existe");
            }
        }catch (Exception e){
            log.error("Error al guardar un tipo de nomina: {}", e.getMessage(), e);
            throw new Exception("Ocurrio un error inesperado al guardar tipo de nomina", e);
        }
    }


  

    public TipoNominaEntity guardarTipoNomina(final TipoNominaEntity request) throws Exception{
        try{
            if(request == null){
                throw new IllegalArgumentException("El request no puede ser null.");
            } else if (tipoNominaRepository.findByTipoNomina(request.getTipoNomina()).isEmpty()) {
                return tipoNominaRepository.save(request);
            }else{
                throw new Exception("El tipo de nomina que se quiere ingresar ya existe");
            }
        }catch (Exception e){
            log.error("Error al guardar un tipo de nomina: {}", e.getMessage(), e);
            throw new Exception("Ocurrio un error inesperado al guardar tipo de nomina", e);
        }
    }

    public List<TipoNominaEntity> obtenerTiposNomina()throws Exception{
        try{
            return tipoNominaRepository.findAll();
        }catch (DataAccessException e){
            log.error("Error al obtener los tipos de nomina: {}", e.getMessage(), e);
            throw new DataRetrievalFailureException("Ocurrio un error al obtener la lista de tipos de nomina.", e);
        }catch (Exception e){
            log.error("Error inesperado en el metodo obtenerTiposNomina: {}", e.getMessage(), e);
            throw new Exception("Ocurrio un error inesperado al obtener la lista de tipos de nomina", e);
        }
    }



    @Transactional
    public TipoNominaEntity actualizarTipoNomina(final TipoNominaEntity request) throws Exception{
        try{
            if(request == null){
                throw new IllegalArgumentException("El request no puede ser null");
            }
            Optional<TipoNominaEntity> tipoNomina = tipoNominaRepository.findById(request.getId());

            if (tipoNomina.isEmpty()){
                throw new Exception("Error al actualizar el Tipo de nomina id no valido");
            }else{
                TipoNominaEntity response = tipoNomina.get();
                actualizarDatosTipoNomina(response, request);
                return tipoNominaRepository.saveAndFlush(response);
            }
        }catch (Exception e){
            log.error("Error inesperado en el metodo actualizarTipoNomina");
            throw new Exception("Ocurrio un error inesperado al actualizar el tipo de Nomina", e);
        }
    }



    public void actualizarDatosTipoNomina(TipoNominaEntity tipoNomina, TipoNominaEntity request){
        tipoNomina.setTipoNomina(request.getTipoNomina());
        tipoNomina.setCicloNomina(request.getCicloNomina());
        tipoNomina.setFechaInicio(request.getFechaInicio());
        tipoNomina.setFechaFin(request.getFechaFin());
        tipoNomina.setEstatus(request.getEstatus());
        tipoNomina.setCicloCalculo(request.getCicloCalculo());
        tipoNomina.setClaveInterna(request.getClaveInterna());
       
    }



    public ResponseEntity<?> obtenerTipoNomina(final Integer id)throws Exception{
        try{
            Optional<TipoNominaEntity> resulT = tipoNominaRepository.findById(id);

            return ResponseEntity.ok(resulT.get());

        }catch (Exception e){
            log.error("Error inesperado en el metodo obtenerTipoNomina: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Ocurrio un error inesperado.");
        }
    }



    @Transactional
    public ResponseEntity<?> elimiarTipoNomina(final Integer id){
        TipoNominaResponse response = new TipoNominaResponse();
        try{
            Optional<TipoNominaEntity> tipoNomina = tipoNominaRepository.findById(id);

            if(tipoNomina.isEmpty()){
                response.setMensaje("No se encontro el tipo de nomina a elminar");
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(response);
            }else {
                tipoNominaRepository.delete(tipoNomina.get());
                response.setMensaje("Tipo de nomina eliminado");
                return ResponseEntity.ok(response);
            }
        }catch (Exception e){
            log.error("Ocurrio un error inesperado al eliminar el tipo de nomina: {}", e.getMessage(), e);
            response.setMensaje("Ocurrio un error al eliminar el tipo de nomina");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(response);
        }
    }
*/

}
