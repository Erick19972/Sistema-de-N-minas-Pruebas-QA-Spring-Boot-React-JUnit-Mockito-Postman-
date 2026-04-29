package rh.api.sistema.configuracion.historial_laboral;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import rh.core.exception.ApiException;
import rh.core.persistence.model.EmpleadoEntity;
import rh.core.persistence.model.HistorialLaboralEntity;
import rh.core.persistence.repository.EmpleadoRepository;
import rh.core.persistence.repository.HistorialLaboralRepository;

import java.util.List;
import java.util.Optional;

@Service
public class HistorialLaboralService {
    private final HistorialLaboralRepository repository;
    private final EmpleadoRepository empleadoRepository;

    /**
     * Constructor para inyectar los repositorios
     * @param repository
     * @param empleadoRepository
     */
    public HistorialLaboralService(HistorialLaboralRepository repository, EmpleadoRepository empleadoRepository) {
        this.repository = repository;
        this.empleadoRepository = empleadoRepository;
    }

    /**
     * Método para obtener el historial laboral de un empleado
     * @param idEmpleado
     * @return
     */
    public ResponseEntity<?> obtenerHistorialLaboral(Integer idEmpleado) {
        if (idEmpleado == null) {
            return ResponseEntity.badRequest().body("El número de empleado no puede ser null");
        }

        try {
            // Verifica si el empleado existe en la base de datos
            Optional<EmpleadoEntity> empleado = empleadoRepository.findById(idEmpleado);
            if (empleado.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("No se encontraron datos para el número de empleado " + idEmpleado);
            }
            // Obtiene el historial laboral asociado al empleado
            List<HistorialLaboralEntity> historial = repository.findByEmpleado_IdNumeroEmpleado(idEmpleado);
            return historial.isEmpty() ? ResponseEntity.notFound().build() : ResponseEntity.ok(historial);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Ocurrió un error inesperado");
        }
    }
}
