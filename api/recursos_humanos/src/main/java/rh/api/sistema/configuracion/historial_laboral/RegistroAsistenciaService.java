package rh.api.sistema.configuracion.historial_laboral;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import rh.core.persistence.model.EmpleadoEntity;
import rh.core.persistence.model.RegistroAsistenciaEntity;
import rh.core.persistence.repository.EmpleadoRepository;
import rh.core.persistence.repository.RegistroAsistenciaRepository;

import java.util.List;
import java.util.Optional;

@Service
public class RegistroAsistenciaService {
    private final RegistroAsistenciaRepository repository;
    private final EmpleadoRepository empleadoRepository;

    /**
     * Constructor para inyectar los repositorios
     * @param repository
     * @param empleadoRepository
     */
    public RegistroAsistenciaService(RegistroAsistenciaRepository repository, EmpleadoRepository empleadoRepository) {
        this.repository = repository;
        this.empleadoRepository = empleadoRepository;
    }

    /**
     * Método para obtener el registro de asistencia de un empleado
     * @param idEmpleado
     * @return
     */
    public ResponseEntity<?> obtenerAsistencia(Integer idEmpleado) {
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
            // Obtiene el registro de asistencia asociado al empleado
            List<RegistroAsistenciaEntity> asistencia = repository.findByEmpleado_IdNumeroEmpleado(idEmpleado);
            return asistencia.isEmpty() ? ResponseEntity.notFound().build() : ResponseEntity.ok(asistencia);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Ocurrió un error inesperado");
        }
    }
}
