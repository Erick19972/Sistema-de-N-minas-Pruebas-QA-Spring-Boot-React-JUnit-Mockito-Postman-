package rh.core.persistence.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "empleado_asignacion")
public class empleadoAsignacionEntity {
    
    @Id
    @Column(name = "id")
    private Integer id;

    @Column(name = "empleado_id")
    private Integer empleadoId;

    @JoinColumn(name="id_tipo_centro")
    @Column(name = "tipo_centro_trabajo_id")
    private Integer tipoCentroTrabajoId;

    @Column(name = "puesto_id")
    private Integer puestoId;

    @Column(name = "fecha_inicio")
    private String fechaInicio;

    @Column(name = "fecha_fin")
    private String fechaFin;
    
}
