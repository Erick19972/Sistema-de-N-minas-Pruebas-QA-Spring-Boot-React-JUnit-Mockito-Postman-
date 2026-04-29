package rh.api.sistema.configuracion.fup;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import rh.core.persistence.model.MovimientoLaboralEntity;
import rh.core.persistence.repository.MovimientoLaboralRepository;

import java.util.List;

@Slf4j
@Service
public class MovimientoLaboralService {


    @Autowired
    private MovimientoLaboralRepository repository;

    /**
     * Metodo para obtener todos los movimientos.
     * @return Lista de objetos.
     */
    public List<MovimientoLaboralEntity> obtenerTodos() {
        return repository.findAll();
    }


    /**
     * Metodo para guardar un movimiento laboral en la base de datos.
     *
     * @param request Objeto con los datos del movimiento laboral a guardar.
     * @return ResponseEntity con un mensaje de éxito si se guarda correctamente,
     *         o un mensaje de error en caso de fallas.
     */
    public ResponseEntity<?> guardar(final MovimientoLaboralEntity request) {
        try {
            validarMovimiento(request); // Validar datos obligatorios

            MovimientoLaboralEntity movimientoEntity = repository.save(request);
            MovimientoLaboralIdResponse response = new MovimientoLaboralIdResponse();
            response.setId(movimientoEntity.getId());

            return ResponseEntity.ok("Movimiento laboral guardado con éxito. ID: " + movimientoEntity.getId());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            log.error("Error al guardar el movimiento laboral: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Ocurrió un error inesperado al guardar el movimiento.");
        }
    }

    /**
     * Metodo para actualizar un movimiento laboral existente en la base de datos.
     *
     * @param movimiento Objeto con los datos actualizados del movimiento laboral.
     * @return ResponseEntity con un mensaje de éxito si se actualiza correctamente,
     *         un mensaje de error si el movimiento no existe o si hay problemas en la validación.
     */
    public ResponseEntity<?> actualizar(MovimientoLaboralEntity movimiento) {
        try {
            validarMovimiento(movimiento); // Validar datos obligatorios

            if (!repository.existsById(movimiento.getId())) {
                return ResponseEntity.badRequest().body("Movimiento no encontrado.");
            }

            MovimientoLaboralEntity movimientoActualizado = repository.save(movimiento);
            MovimientoLaboralIdResponse response = new MovimientoLaboralIdResponse();
            response.setId(movimientoActualizado.getId());

            return ResponseEntity.ok("Movimiento laboral actualizado con éxito. ID: " + movimientoActualizado.getId());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            log.error("Error al actualizar el movimiento laboral: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Ocurrió un error inesperado al actualizar el movimiento.");
        }
    }

    /**
     * Metodo para validar los datos obligatorios de un movimiento laboral.
     *
     * @param movimiento Objeto con los datos del movimiento laboral.
     * @throws IllegalArgumentException Si los datos requeridos no están presentes.
     */
    private void validarMovimiento(MovimientoLaboralEntity movimiento) {
        if (movimiento.getIdTipoMovimiento() == null) {
            throw new IllegalArgumentException("El tipo de movimiento es obligatorio.");
        }
        if (movimiento.getMotivo() == null || movimiento.getMotivo().isEmpty()) {
            throw new IllegalArgumentException("El motivo es obligatorio.");
        }
    }
}
