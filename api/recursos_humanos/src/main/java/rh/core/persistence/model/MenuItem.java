package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "menu_items")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MenuItem {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer id;

    @Column
    private String tipoItem;
    @Column
    private String icono;
    @Column
    private String link;
    @Column
    private String bgImagen;
    @Column
    private Integer secuencia;
    @Column
    private Integer parentId;
    @Column
    private Boolean habilitado;
    @Column
    private String title;

}
