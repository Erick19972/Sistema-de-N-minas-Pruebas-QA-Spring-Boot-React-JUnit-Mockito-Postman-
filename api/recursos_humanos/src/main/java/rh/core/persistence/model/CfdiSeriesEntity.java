package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

@Data
@Entity
@Table(name = "cfdi_series")
public class CfdiSeriesEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id") // Esta es la PK
    private Long id;

    @Column(name = "serie")
    private String serie;

    @Column(name = "folio_inicial")
    private String folioInicial;

    @Column(name = "folio_final")
    private String folioFinal;

    @Column(name = "folio_actual")
    private String folioActual;

    @Temporal(TemporalType.DATE)
    @Column(name = "fecha_creacion")
    private Date fechaCreacion;

    @Column(name = "id_emisor")
    private Long idEmisor;

     
}
