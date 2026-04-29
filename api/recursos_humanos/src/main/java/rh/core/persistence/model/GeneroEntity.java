package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "genero")
public class GeneroEntity {

    @Id
    @Column(name = "id")
    private Integer id;

    @Column(name = "tipo")
    private String tipo;

}
