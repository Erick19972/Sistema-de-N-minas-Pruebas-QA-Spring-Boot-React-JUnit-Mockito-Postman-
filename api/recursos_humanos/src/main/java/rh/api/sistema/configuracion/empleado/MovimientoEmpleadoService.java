package rh.api.sistema.configuracion.empleado;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import rh.api.sistema.configuracion.empleado.interfaces.MovimientoEmpleadoDTO;
import rh.core.persistence.model.MovimientoEmpleadoEntity;
import rh.core.persistence.repository.MovimientoEmpleadoRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Servicio para gestionar los movimientos de empleados.
 */
@Service
@Slf4j
public class MovimientoEmpleadoService {

    @Autowired
    private MovimientoEmpleadoRepository movimientoEmpleadoRepository;

    /**
     * Inserta un nuevo movimiento de empleado en la base de datos.
     * @param movimientoDTO Datos del movimiento a registrar.
     * @return ResponseEntity con el resultado de la operación.
     */
    public ResponseEntity<?> insertarMovimiento(MovimientoEmpleadoDTO movimientoDTO) {
        try {
            MovimientoEmpleadoEntity movimiento = new MovimientoEmpleadoEntity();
            movimiento.setIdNumeroEmpleado(movimientoDTO.getIdNumeroEmpleado());
            movimiento.setIdTipoMovimiento(movimientoDTO.getIdTipoMovimiento());
            movimiento.setFechaAplicacion(movimientoDTO.getFechaAplicacion());
            movimiento.setEstado(movimientoDTO.getEstado());
            movimiento.setUsuarioRegistro(movimientoDTO.getUsuarioRegistro());
            movimiento.setFechaRegistro(LocalDateTime.now());

            movimientoEmpleadoRepository.save(movimiento);
            return ResponseEntity.ok("Movimiento registrado exitosamente");
        } catch (Exception e) {
            log.error("Error al insertar movimiento de empleado: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Ocurrió un error al registrar el movimiento");
        }
    }

    /**
     * Actualiza un movimiento de empleado existente.
     * @param idMovimiento Identificador del movimiento a actualizar.
     * @param movimientoDTO Datos actualizados del movimiento.
     * @return ResponseEntity con el resultado de la operación.
     */
    public ResponseEntity<?> actualizarMovimiento(Integer idMovimiento, MovimientoEmpleadoDTO movimientoDTO) {
        try {
            Optional<MovimientoEmpleadoEntity> optionalMovimiento = movimientoEmpleadoRepository.findById(idMovimiento);

            if (optionalMovimiento.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Movimiento no encontrado con ID: " + idMovimiento);
            }

            MovimientoEmpleadoEntity movimiento = optionalMovimiento.get();

            if (movimientoDTO.getIdTipoMovimiento() != null) {
                movimiento.setIdTipoMovimiento(movimientoDTO.getIdTipoMovimiento());
            }
            if (movimientoDTO.getFechaAplicacion() != null) {
                movimiento.setFechaAplicacion(movimientoDTO.getFechaAplicacion());
            }
            if (movimientoDTO.getEstado() != null) {
                movimiento.setEstado(movimientoDTO.getEstado());
            }

            movimiento.setUsuarioActualiza(null); // UsuarioActualiza se deja en null por ahora
            movimiento.setFechaActualiza(LocalDateTime.now());

            movimientoEmpleadoRepository.save(movimiento);
            return ResponseEntity.ok("Movimiento actualizado exitosamente");
        } catch (Exception e) {
            log.error("Error al actualizar movimiento: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Ocurrió un error al actualizar el movimiento");
        }
    }

    /**
     * Obtiene la lista de movimientos de un empleado.
     * @param idNumeroEmpleado Identificador del empleado.
     * @return Lista de movimientos del empleado.
     */
    public List<MovimientoEmpleadoDTO> obtenerMovimientos(Integer idNumeroEmpleado) {
        List<MovimientoEmpleadoEntity> movimientos = movimientoEmpleadoRepository.findByIdNumeroEmpleado(idNumeroEmpleado);

        return movimientos.stream().map(mov -> {
            MovimientoEmpleadoDTO dto = new MovimientoEmpleadoDTO();
            dto.setIdNumeroEmpleado(mov.getIdNumeroEmpleado());
            dto.setIdTipoMovimiento(mov.getIdTipoMovimiento());
            dto.setFechaAplicacion(mov.getFechaAplicacion());
            dto.setEstado(mov.getEstado());
            dto.setUsuarioRegistro(mov.getUsuarioRegistro());
            return dto;
        }).collect(Collectors.toList());
    }

    /**
     * Elimina un movimiento de empleado si su estado es "Pendiente".
     * @param id Identificador del movimiento a eliminar.
     * @return ResponseEntity con el resultado de la operación.
     */
    public ResponseEntity<?> eliminarMovimiento(Integer id) {
        try {
            Optional<MovimientoEmpleadoEntity> movimientoOpt = movimientoEmpleadoRepository.findById(id);

            if (movimientoOpt.isPresent()) {
                MovimientoEmpleadoEntity movimiento = movimientoOpt.get();

                if ("Pendiente".equalsIgnoreCase(movimiento.getEstado())) {
                    movimientoEmpleadoRepository.deleteById(id);
                    return ResponseEntity.ok("Movimiento eliminado exitosamente");
                }
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Solo se pueden eliminar movimientos en estado 'Pendiente'");
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Movimiento no encontrado con ID: " + id);
        } catch (Exception e) {
            log.error("Error al eliminar movimiento: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Ocurrió un error al eliminar el movimiento");
        }
    }
}
