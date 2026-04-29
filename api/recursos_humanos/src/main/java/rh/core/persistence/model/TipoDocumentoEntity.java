package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "tipo_documento")
public class TipoDocumentoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "nombre_documento")
    private String nombreDocumento;

    @Column(name = "descripcion")
    private String descripcion;

    @Column(name = "tipo_tramite_id")
    private Integer tipoTramiteId;

    @Column(name = "tipo_autorizacion_id")
    private Integer tipoAutorizacionId;

    @Column(name = "habilitado")
    private Boolean habilitado;

    @Column(name =  "tipo_carga_id")
    private Integer tipoCargaId;

    @Column(name = "num_firmas_requeridas")
    private Integer numFirmasRequeridas;
}
