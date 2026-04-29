package rh.core.persistence.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "puesto")
public class PuestoEntity {

    @Id
    @Column(name = "id")
    private Integer id;

    @Column(name = "gerente_id")
    private Integer gerenteId;

    @Column(name = "nombre")
    private String nombre;

    @Column(name = "descripcion")
    private String descripcion;

}
