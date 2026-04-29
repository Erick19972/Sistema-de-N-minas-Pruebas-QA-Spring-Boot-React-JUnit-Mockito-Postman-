package rh.core.persistence.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "codigo_nombramiento")
public class CodigoNombramientoEntity {
    
    @Id
    @Column(name = "id_codigo_nombramiento")
    private Integer idCodigoNombramiento;

    @Column(name = "codigo")
    private String codigo;

    @Column(name = "descripcion")
    private String descripcion;
}
