package rh.api.sistema.configuracion.nomina_origen_recurso;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataRetrievalFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rh.core.persistence.model.NominaOrigenRecursoEntity;
import rh.core.persistence.repository.NominaOrigenRecursosRepository;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class NominaOrigienRecursoService {

    @Autowired
    private NominaOrigenRecursosRepository nominaOrigenRecursoRepository;

    public NominaOrigenRecursoEntity guardarNominaOrigenRecursos(final NominaOrigenRecursoEntity request) throws Exception{
        try{
            if(request == null){
                throw new IllegalArgumentException("El request no puede ser null.");
            } else if (nominaOrigenRecursoRepository.findByOrigenRecurso(request.getOrigenRecurso()).isEmpty()) {
                return nominaOrigenRecursoRepository.save(request);
            }else{
                throw new Exception("El origen recurso que se quiere ingresar ya existe");
            }
        }catch (Exception e){
            log.error("Error al guardar un origen recurso: {}", e.getMessage(), e);
            throw new Exception("Ocurrio un error inesperado al guardar origen recurso", e);
        }
    }

    public List<NominaOrigenRecursoEntity> obtenerNominaOrigenRecurso()throws Exception{
        try{
            return nominaOrigenRecursoRepository.findAll();
        }catch (DataAccessException e){
            log.error("Error al obtener los origen recursos: {}", e.getMessage(), e);
            throw new DataRetrievalFailureException("Ocurrio un error al obtener la lista de origen recursos.", e);
        }catch (Exception e){
            log.error("Error inesperado en el metodo obtener los origen recursos: {}", e.getMessage(), e);
            throw new Exception("Ocurrio un error inesperado al obtener los origen recursos", e);
        }
    }

    @Transactional
    public NominaOrigenRecursoEntity actualizarNominaOrigenRecurso(final NominaOrigenRecursoEntity request) throws Exception{
        try{
            if(request == null){
                throw new IllegalArgumentException("El request no puede ser null");
            }
            Optional<NominaOrigenRecursoEntity> origenRecurso = nominaOrigenRecursoRepository.findById(request.getId());

            if (origenRecurso.isEmpty()){
                throw new Exception("Error al actualizar el origen recurso id no valido");
            }else{
                NominaOrigenRecursoEntity response = origenRecurso.get();
                actualizarDatosNominaOrigenRecurso(response, request);
                return nominaOrigenRecursoRepository.saveAndFlush(response);
            }
        }catch (Exception e){
            log.error("Error inesperado en el metodo actualizarNominaOrigenRecurso");
            throw new Exception("Ocurrio un error inesperado al actualizar el origen recurso", e);
        }
    }

    public void actualizarDatosNominaOrigenRecurso(NominaOrigenRecursoEntity banco, NominaOrigenRecursoEntity request) {
        if (banco == null || request == null) {
            throw new IllegalArgumentException("Los parámetros origen recurso y request no pueden ser nulos.");
        }
    
        // Validar y asignar clave
        if (request.getClave() != null && !request.getClave().trim().isEmpty()) {
            banco.setClave(request.getClave().trim());
        }
    
        // Validar y asignar descripción
        if (request.getDescripcion() != null && !request.getDescripcion().trim().isEmpty()) {
            banco.setDescripcion(request.getDescripcion().trim());
        }
    
        // Validar y asignar origen recurso
        if (request.getOrigenRecurso() != null && !request.getOrigenRecurso().trim().isEmpty()) {
            banco.setOrigenRecurso(request.getOrigenRecurso().trim());
        }

        // Validar y asignar estatus (solo si está dentro de un rango válido)
        if (request.getEstatus() != null && request.getEstatus() >= 0) {
            banco.setEstatus(request.getEstatus());
        } else if (request.getEstatus() != null) {
            throw new IllegalArgumentException("El estatus debe ser un número entero positivo.");
        }
    }
    

    public ResponseEntity<?> obtenerNominaOrigenRecurso(final Integer id)throws Exception{
        try{
            Optional<NominaOrigenRecursoEntity> resulT = nominaOrigenRecursoRepository.findById(id);

            return ResponseEntity.ok(resulT.get());

        }catch (Exception e){
            log.error("Error inesperado en el metodo obtenerNominaOrigenRecurso: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Ocurrio un error inesperado.");
        }
    }

    @Transactional
    public ResponseEntity<?> eliminarOrigenRecurso(final Integer id){
        NominaOrigenRecusoResponse response = new NominaOrigenRecusoResponse();
        try{
            Optional<NominaOrigenRecursoEntity> nominaOrigenRecurso = nominaOrigenRecursoRepository.findById(id);

            if(nominaOrigenRecurso.isEmpty()){
                response.setMensaje("No se encontro el origen recurso a elminar");
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(response);
            }else {
                nominaOrigenRecursoRepository.delete(nominaOrigenRecurso.get());
                response.setMensaje("origen recurso nomina eliminado");
                return ResponseEntity.ok(response);
            }
        }catch (Exception e){
            log.error("Ocurrio un error inesperado al eliminar el origen recurso: {}", e.getMessage(), e);
            response.setMensaje("Ocurrio un error al eliminar origen recurso");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(response);
        }
    }

   
}
