package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "ram")
public class RamEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "grupos_y_docentes")
    private Integer gruposYDocentes;

    @Column(name = "turno")
    private String turno;

    @Column(name = "minimo")
    private Integer minimo;

    @Column(name = "maximo")
    private Integer maximo;

    @Column(name = "tipo_escuela_id")
    private Integer tipoEscuelaId;
}
