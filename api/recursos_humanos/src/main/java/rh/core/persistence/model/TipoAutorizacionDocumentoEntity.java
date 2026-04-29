package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "tipo_autorizacion_documento")
public class TipoAutorizacionDocumentoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "nombre_autorizacion")
    private String nombreAutorizacion;

    @Column(name = "necesita_firma")
    private Boolean necesitaFirma;

    @Column(name = "tipo_firma")
    private String tipoFirma;
}
