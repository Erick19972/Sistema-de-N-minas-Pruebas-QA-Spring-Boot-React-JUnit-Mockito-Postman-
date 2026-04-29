package rh.api.sistema.configuracion.nomina_bancos;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataRetrievalFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rh.core.persistence.model.NominaBancosEntity;
import rh.core.persistence.repository.NominaBancosRepository;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class NominaBancosService {

    @Autowired
    private NominaBancosRepository nominaBancosRepository;

    public NominaBancosEntity guardarNominaBancos(final NominaBancosEntity request) throws Exception{
        try{
            if(request == null){
                throw new IllegalArgumentException("El request no puede ser null.");
            } else if (nominaBancosRepository.findByNombreRazonSocial(request.getNombreRazonSocial()).isEmpty()) {
                return nominaBancosRepository.save(request);
            }else{
                throw new Exception("El banco que se quiere ingresar ya existe");
            }
        }catch (Exception e){
            log.error("Error al guardar un banco: {}", e.getMessage(), e);
            throw new Exception("Ocurrio un error inesperado al guardar banco", e);
        }
    }

    public List<NominaBancosEntity> obtenerNominaBancos()throws Exception{
        try{
            return nominaBancosRepository.findAll();
        }catch (DataAccessException e){
            log.error("Error al obtener los bancos: {}", e.getMessage(), e);
            throw new DataRetrievalFailureException("Ocurrio un error al obtener la lista de bancos.", e);
        }catch (Exception e){
            log.error("Error inesperado en el metodo obtener los bancos: {}", e.getMessage(), e);
            throw new Exception("Ocurrio un error inesperado al obtener los bancos", e);
        }
    }

    @Transactional
    public NominaBancosEntity actualizarNominaBanco(final NominaBancosEntity request) throws Exception{
        try{
            if(request == null){
                throw new IllegalArgumentException("El request no puede ser null");
            }
            Optional<NominaBancosEntity> bancoNomina = nominaBancosRepository.findById(request.getId());

            if (bancoNomina.isEmpty()){
                throw new Exception("Error al actualizar el banco id no valido");
            }else{
                NominaBancosEntity response = bancoNomina.get();
                actualizarDatosNominaBanco(response, request);
                return nominaBancosRepository.saveAndFlush(response);
            }
        }catch (Exception e){
            log.error("Error inesperado en el metodo actualizarNominaBanco");
            throw new Exception("Ocurrio un error inesperado al actualizar el banco", e);
        }
    }

    public void actualizarDatosNominaBanco(NominaBancosEntity banco, NominaBancosEntity request) {
        if (banco == null || request == null) {
            throw new IllegalArgumentException("Los parámetros banco y request no pueden ser nulos.");
        }
    
        // Validar y asignar clave
        if (request.getClave() != null && !request.getClave().trim().isEmpty()) {
            banco.setClave(request.getClave().trim());
        }
    
        // Validar y asignar descripción
        if (request.getDescripcion() != null && !request.getDescripcion().trim().isEmpty()) {
            banco.setDescripcion(request.getDescripcion().trim());
        }
    
        // Validar y asignar nombre o razón social
        if (request.getNombreRazonSocial() != null && !request.getNombreRazonSocial().trim().isEmpty()) {
            banco.setNombreRazonSocial(request.getNombreRazonSocial().trim());
        }
    
        // Validar y asignar fecha de inicio (asegurando que no se sobrescriba con una fecha inválida)
        if (request.getFechaInicio() != null) {
            banco.setFechaInicio(request.getFechaInicio());
        }
    
        // Validar y asignar fecha de fin (asegurando que no sea menor a la fecha de inicio)
        if (request.getFechaFin() != null) {
            if (banco.getFechaInicio() == null || !request.getFechaFin().before(banco.getFechaInicio())) {
                banco.setFechaFin(request.getFechaFin());
            } else {
                throw new IllegalArgumentException("La fecha de fin no puede ser anterior a la fecha de inicio.");
            }
        }
    
        // Validar y asignar estatus (solo si está dentro de un rango válido)
        if (request.getEstatus() != null && request.getEstatus() >= 0) {
            banco.setEstatus(request.getEstatus());
        } else if (request.getEstatus() != null) {
            throw new IllegalArgumentException("El estatus debe ser un número entero positivo.");
        }
    }
    

    public ResponseEntity<?> obtenerNominaBanco(final Integer id)throws Exception{
        try{
            Optional<NominaBancosEntity> resulT = nominaBancosRepository.findById(id);

            return ResponseEntity.ok(resulT.get());

        }catch (Exception e){
            log.error("Error inesperado en el metodo obtenerNominaBanco: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Ocurrio un error inesperado.");
        }
    }

    @Transactional
    public ResponseEntity<?> eliminarNominaBanco(final Integer id){
        NominaBancosResponse response = new NominaBancosResponse();
        try{
            Optional<NominaBancosEntity> nominaBanco = nominaBancosRepository.findById(id);

            if(nominaBanco.isEmpty()){
                response.setMensaje("No se encontro el banco a elminar");
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(response);
            }else {
                nominaBancosRepository.delete(nominaBanco.get());
                response.setMensaje("Banco nomina eliminado");
                return ResponseEntity.ok(response);
            }
        }catch (Exception e){
            log.error("Ocurrio un error inesperado al eliminar el banco: {}", e.getMessage(), e);
            response.setMensaje("Ocurrio un error al eliminar banco");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(response);
        }
    }

   
}
