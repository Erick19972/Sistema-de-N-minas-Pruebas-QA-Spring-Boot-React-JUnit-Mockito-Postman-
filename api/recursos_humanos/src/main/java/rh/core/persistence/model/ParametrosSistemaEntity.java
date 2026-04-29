package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "parametros_sistema")
public class ParametrosSistemaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "pantalla")
    private String pantalla;

    @Column(name = "nombre_parametro")
    private String nombre_parametro;

    @Column(name = "valor_parametro")
    private String valor_parametro;
}
