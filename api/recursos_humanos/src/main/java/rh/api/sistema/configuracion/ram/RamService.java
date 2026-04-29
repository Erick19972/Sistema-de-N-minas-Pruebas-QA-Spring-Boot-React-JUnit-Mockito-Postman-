package rh.api.sistema.configuracion.ram;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataRetrievalFailureException;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rh.core.persistence.model.RamEntity;
import rh.core.persistence.repository.RamRepository;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class RamService {

    @Autowired
    private RamRepository ramRepository;

    public ResponseEntity<?> guardarRam(final RamEntity request)throws Exception{
        try{
            if(request == null)
                throw new IllegalArgumentException("El request no puede ser null");

            return ResponseEntity.ok(ramRepository.save(request));
        }catch (Exception e){
            log.error("Error al guardar al ram: {}", e.getMessage(),e);
            throw new Exception("Ocurrio un errro inesperado al guardar la ram: ", e);
        }
    }

    public List<RamDataProjection> obtenerListaRams() throws Exception{
        try{
            return ramRepository.buscarListaRams();
        }catch (DataAccessException e){
            log.error("Error al obtener la lista de rams: {}", e.getMessage(),e);
            throw new DataRetrievalFailureException("Ocurrio un error al obtener la lista de rams. ", e);
        }catch (Exception e){
            log.error("Error inesperado en el metodo obtenerListaRams: {}" , e.getMessage(),e);
            throw new Exception("Ocurrio un error inesperado al obtener la lista de Rams ", e);
        }
    }

    public RamEntity obtenerRamPorId(final Long id) throws Exception{
        try{
            Optional<RamEntity> resulR = ramRepository.findById(id);

            if(resulR.isEmpty()){
                throw new IllegalArgumentException("El id ingresado no existe en la base de datos");
            }

            return resulR.get();

        }catch (Exception e){
            log.error("Error en el metodo obtenerRamPorId: {}", e.getMessage(), e);
            throw new Exception("Ocurrio un error inesperado al obtener el Ram ", e);
        }
    }

    public RamDataProjection obtenerRamDataPorId(final Long id) throws Exception{
        try{
            Optional<RamDataProjection> resulR = Optional.ofNullable(ramRepository.buscarRamDataPorId(id));

            if(resulR.isEmpty()){
                throw new IllegalArgumentException("El id ingresado no existe en la base de datos");
            }

            return resulR.get();

        }catch (Exception e){
            log.error("Error en el metodo obtenerRamPorId: {}", e.getMessage(), e);
            throw new Exception("Ocurrio un error inesperado al obtener el Ram ", e);
        }
    }

    @Transactional
    public ResponseEntity<?> actualizarRam(RamEntity request) throws Exception{
        try{
            if (request == null)
                throw new IllegalArgumentException("El request no puede ser null");

            Optional<RamEntity> ram = ramRepository.findById(request.getId());

            if(ram.isEmpty())
                throw new Exception("Error al axtualizar la Ram el id no existe");
            else {
                RamEntity response = ram.get();
                actualizarDatosRam(response, request);
                return ResponseEntity.ok(ramRepository.saveAndFlush(response));
            }

        }catch (Exception e){
            log.error("Error inesperado en el metodo actualizarRam {}", e.getMessage(), e);
            throw new Exception("Error inesperado al actualizar la Ram. ", e);
        }
    }

    @Transactional
    public ResponseEntity<?> eliminarRam(final Long id)throws Exception{
        RamResponse response = new RamResponse();
        try{

            Optional<RamEntity> ram = ramRepository.findById(id);

            if(ram.isEmpty())
                throw new Exception("El id ingresado no se encontro.");
            else {
                ramRepository.delete(ram.get());
                response.setMensaje("Elemento eliminado");
                return ResponseEntity.ok(response);
            }

        }catch (Exception e) {
            log.error("Ocurrio un error al intentar eliminar la Ram: {}", e.getMessage(), e);
            throw new Exception("Ocurrio un error al intentar eliminar la Ram", e);
        }
    }

    public void actualizarDatosRam (RamEntity ram, RamEntity request){
        ram.setGruposYDocentes(request.getGruposYDocentes());
        ram.setTurno(request.getTurno());
        ram.setMinimo(request.getMinimo());
        ram.setMaximo(request.getMaximo());
    }



}
