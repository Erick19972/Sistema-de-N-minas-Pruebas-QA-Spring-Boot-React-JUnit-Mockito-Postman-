package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "cat_tipo_justificante")
public class CatTipoJustificanteEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id") // Esta es la PK
    private Long id;

    @Column(name = "nombre")
    private String nombre;

    @Column(name = "prefijo")
    private String prefijo;

    @Column(name = "habilitado")
    private Integer habilitado;

    @Column(name = "orden")
    private Integer orden;

}
