package rh.api.sistema.configuracion.empleado;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import rh.api.sistema.configuracion.empleado.dto.PermisoLicenciaDTO;
import rh.core.persistence.model.PermisoLicenciaEntity;
import rh.core.persistence.repository.PermisoLicenciaRepository;
import rh.core.persistence.repository.EmpleadoRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class PermisoLicenciaService {

    @Autowired
    private PermisoLicenciaRepository permisoRepository;

    @Autowired
    private EmpleadoRepository empleadoRepository;

    public ResponseEntity<?> obtenerPermisosPorEmpleado(Integer empleadoId) {
        try {
            if (empleadoId == null) {
                throw new IllegalArgumentException("El ID del empleado no puede ser null");
            }

            List<PermisoLicenciaEntity> permisos = permisoRepository.findByEmpleadoIdOrderByFechaSolicitudDesc(empleadoId);
            List<PermisoLicenciaDTO> permisosDTO = permisos.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());

            return ResponseEntity.ok(permisosDTO);
        } catch (Exception e) {
            log.error("Error al obtener permisos del empleado: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al obtener los permisos");
        }
    }

    public ResponseEntity<?> filtrarPermisos(Integer empleadoId, String tipo, LocalDate fechaInicio, LocalDate fechaFin) {
        try {
            List<PermisoLicenciaEntity> permisos = permisoRepository.findByFilters(empleadoId, tipo, fechaInicio, fechaFin);
            List<PermisoLicenciaDTO> permisosDTO = permisos.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());

            return ResponseEntity.ok(permisosDTO);
        } catch (Exception e) {
            log.error("Error al filtrar permisos: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al filtrar los permisos");
        }
    }

    public ResponseEntity<?> guardarPermiso(Integer empleadoId, PermisoLicenciaEntity permiso) {
        try {
            permiso.setEmpleadoId(empleadoId);
            permiso.setFechaSolicitud(LocalDateTime.now());
            permiso.setFechaRegistro(LocalDateTime.now());
            permiso.setStatus("PENDIENTE");

            PermisoLicenciaEntity saved = permisoRepository.save(permiso);
            return ResponseEntity.ok(mapToDTO(saved));
        } catch (Exception e) {
            log.error("Error al guardar permiso: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al guardar el permiso");
        }
    }

    public ResponseEntity<?> actualizarEstadoPermiso(Long permisoId, String nuevoEstado, String observaciones) {
        try {
            PermisoLicenciaEntity permiso = permisoRepository.findById(permisoId)
                .orElseThrow(() -> new IllegalArgumentException("Permiso no encontrado"));

            permiso.setStatus(nuevoEstado);
            permiso.setObservaciones(observaciones);
            permiso.setFechaActualiza(LocalDateTime.now());

            PermisoLicenciaEntity updated = permisoRepository.save(permiso);
            return ResponseEntity.ok(mapToDTO(updated));
        } catch (Exception e) {
            log.error("Error al actualizar estado del permiso: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al actualizar el estado del permiso");
        }
    }

    private PermisoLicenciaDTO mapToDTO(PermisoLicenciaEntity entity) {
        PermisoLicenciaDTO dto = new PermisoLicenciaDTO();
        dto.setId(entity.getId());
        dto.setEmpleadoId(entity.getEmpleadoId());
        dto.setTipoPermiso(entity.getTipoPermiso());
        dto.setFechaSolicitud(entity.getFechaSolicitud());
        dto.setFechaInicio(entity.getFechaInicio());
        dto.setFechaFin(entity.getFechaFin());
        dto.setStatus(entity.getStatus());
        dto.setMotivo(entity.getMotivo());
        dto.setObservaciones(entity.getObservaciones());

        empleadoRepository.findById(entity.getEmpleadoId()).ifPresent(empleado -> {
            dto.setNumeroEmpleado(empleado.getIdNumeroEmpleado().toString());
        });

        return dto;
    }
}
