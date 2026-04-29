package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import rh.api.sistema.configuracion.empleado.Empleado;

import java.time.LocalDate;

@Entity
@Table(name = "historial_laboral")
@Getter
@Setter
public class HistorialLaboralEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "id_empleado", referencedColumnName = "id_numero_empleado", nullable = false)
    private EmpleadoEntity empleado;

    @Column(name = "fecha_inicio")
    private LocalDate fechaInicio;

    @Column(name = "fecha_fin")
    private LocalDate fechaFin;

    @Column(name = "puesto")
    private String puesto;
}