package rh.api.sistema.configuracion.nomina_periocidad_pago;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataRetrievalFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rh.core.persistence.model.NominaPeriocidadPagoEntity;
import rh.core.persistence.repository.NominaPeriocidadPagoRepository;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class NominaPeriocidadPagoService {

    @Autowired
    private NominaPeriocidadPagoRepository nominaPeriocidadRepository;

    public NominaPeriocidadPagoEntity guardarNominaPeriocidadPago(final NominaPeriocidadPagoEntity request) throws Exception{
        try{
            if(request == null){
                throw new IllegalArgumentException("El request no puede ser null.");
            } else if (nominaPeriocidadRepository.findByDescripcion(request.getDescripcion()).isEmpty()) {
                return nominaPeriocidadRepository.save(request);
            }else{
                throw new Exception("La periocidad de pago banco que se quiere ingresar ya existe");
            }
        }catch (Exception e){
            log.error("Error al guardar una periocidad de pago: {}", e.getMessage(), e);
            throw new Exception("Ocurrio un error inesperado al guardar periocidad de pago", e);
        }
    }

    public List<NominaPeriocidadPagoEntity> obtenerNominaPeriocidadPago()throws Exception{
        try{
            return nominaPeriocidadRepository.findAll();
        }catch (DataAccessException e){
            log.error("Error al obtener los bancos: {}", e.getMessage(), e);
            throw new DataRetrievalFailureException("Ocurrio un error al obtener la lista de periocidad de pagos.", e);
        }catch (Exception e){
            log.error("Error inesperado en el metodo obtener las periocidad de pago: {}", e.getMessage(), e);
            throw new Exception("Ocurrio un error inesperado al obtener las periocidad de pago", e);
        }
    }

    @Transactional
    public NominaPeriocidadPagoEntity actualizarNominaPeriocidadPago(final NominaPeriocidadPagoEntity request) throws Exception{
        try{
            if(request == null){
                throw new IllegalArgumentException("El request no puede ser null");
            }
            Optional<NominaPeriocidadPagoEntity> bancoNomina = nominaPeriocidadRepository.findById(request.getId());

            if (bancoNomina.isEmpty()){
                throw new Exception("Error al actualizar la periocidad de pago id no valido");
            }else{
                NominaPeriocidadPagoEntity response = bancoNomina.get();
                actualizarDatosNominaPeriocidadPago(response, request);
                return nominaPeriocidadRepository.saveAndFlush(response);
            }
        }catch (Exception e){
            log.error("Error inesperado en el metodo actualizarNominaPeriocidadPago");
            throw new Exception("Ocurrio un error inesperado al actualizar la periocidad de pago", e);
        }
    }

    public void actualizarDatosNominaPeriocidadPago(NominaPeriocidadPagoEntity banco, NominaPeriocidadPagoEntity request) {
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
    
        // Validar y asignar periocidad pago
        if (request.getPeriocidadPago() != null && !request.getPeriocidadPago().trim().isEmpty()) {
            banco.setPeriocidadPago(request.getPeriocidadPago().trim());
        }
    
        // Validar y asignar fecha de inicio (asegurando que no se sobrescriba con una fecha inválida)
        if (request.getFechaInicioVigencia() != null) {
            banco.setFechaInicioVigencia(request.getFechaInicioVigencia());
        }
    
        // Validar y asignar fecha de fin (asegurando que no sea menor a la fecha de inicio)
        if (request.getFechaFinVigencia() != null) {
            if (banco.getFechaFinVigencia() == null || !request.getFechaFinVigencia().before(banco.getFechaInicioVigencia())) {
                banco.setFechaFinVigencia(request.getFechaFinVigencia());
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
    

    public ResponseEntity<?> obtenerNominaPeriocidadPago(final Integer id)throws Exception{
        try{
            Optional<NominaPeriocidadPagoEntity> resulT = nominaPeriocidadRepository.findById(id);

            return ResponseEntity.ok(resulT.get());

        }catch (Exception e){
            log.error("Error inesperado en el metodo obtenerNominaPeriocidadPagoPago: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Ocurrio un error inesperado.");
        }
    }

    @Transactional
    public ResponseEntity<?> eliminarNominaPeriocidadPago(final Integer id){
        NominaPeriocidadPagoResponse response = new NominaPeriocidadPagoResponse();
        try{
            Optional<NominaPeriocidadPagoEntity> nominaPeriocidadPago = nominaPeriocidadRepository.findById(id);

            if(nominaPeriocidadPago.isEmpty()){
                response.setMensaje("No se encontro la periocidad de pago a elminar");
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(response);
            }else {
                nominaPeriocidadRepository.delete(nominaPeriocidadPago.get());
                response.setMensaje("periocidad de pago nomina eliminado");
                return ResponseEntity.ok(response);
            }
        }catch (Exception e){
            log.error("Ocurrio un error inesperado al eliminar la periocidad de pago: {}", e.getMessage(), e);
            response.setMensaje("Ocurrio un error al eliminar periocidad de pago");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(response);
        }
    }

   
}
