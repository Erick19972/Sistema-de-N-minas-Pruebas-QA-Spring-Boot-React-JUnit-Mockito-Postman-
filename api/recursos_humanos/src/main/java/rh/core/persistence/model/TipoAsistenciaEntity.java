package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Data;

// tipo_asistencia
@Data
@Entity
@Table(name = "tipo_asistencia")
public class TipoAsistenciaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "nombre")
    private String nombre;
}
