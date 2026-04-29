package rh.core.persistence.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "tipo_incidencia")
public class TipoIncidenciaEntity {
   
    @Id
    @Column(name = "id_tipo_incidencia")
    private Integer idTipoIncidencia;

    @Column(name = "clave")
    private String clave;

    @Column(name = "descripcion")
    private String descripcion;

}
