package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "tipo_movimientos_revision")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class TipoMovimientoRevisionNominaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name= "descripcion")
    private String descripcion;

}
