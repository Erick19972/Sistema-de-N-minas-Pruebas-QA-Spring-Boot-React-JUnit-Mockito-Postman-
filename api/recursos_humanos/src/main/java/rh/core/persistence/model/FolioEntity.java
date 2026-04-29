package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

@Data
@Entity
@Table(name = "folio")
public class FolioEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id") // Esta es la PK
    private Long id;

    @Column(name = "id_tipo_folio")
    private Long idTipoFolio;

    @Column(name = "folio")
    private String folio;

    @Column(name = "anio")
    private Integer anio;

    @Temporal(TemporalType.DATE)
    @Column(name = "fecha_creacion")
    private Date fechaCreacion;

     // Consecutivo del ciclo ACTUAL (>= umbral)
    @Column(name = "id_consecutivo")
    private Integer idConsecutivo;

}