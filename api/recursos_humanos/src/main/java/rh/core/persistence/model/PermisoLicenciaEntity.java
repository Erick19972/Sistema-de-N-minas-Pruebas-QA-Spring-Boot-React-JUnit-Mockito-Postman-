package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;
import java.time.LocalDate;

@Entity
@Table(name = "permisos_licencias")
@Getter
@Setter
public class PermisoLicenciaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "empleado_id")
    private Integer empleadoId;
    
    @Column(name = "tipo_permiso")
    private String tipoPermiso;
    
    @Column(name = "fecha_solicitud")
    private LocalDateTime fechaSolicitud;
    
    @Column(name = "fecha_inicio")
    private LocalDate fechaInicio;
    
    @Column(name = "fecha_fin")
    private LocalDate fechaFin;
    
    @Column(name = "status")
    private String status;
    
    @Column(name = "motivo")
    private String motivo;
    
    @Column(name = "observaciones")
    private String observaciones;
    
    @Column(name = "usuario_registro")
    private String usuarioRegistro;
    
    @Column(name = "fecha_registro")
    private LocalDateTime fechaRegistro;
    
    @Column(name = "usuario_actualiza")
    private String usuarioActualiza;
    
    @Column(name = "fecha_actualiza")
    private LocalDateTime fechaActualiza;
}
