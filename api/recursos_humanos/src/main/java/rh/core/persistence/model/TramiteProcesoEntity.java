package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "tramite_procesos", schema = "public")
public class TramiteProcesoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_tipo_tramite", referencedColumnName = "id")
    private TipoTramiteEntity tipoTramite;

    @Column(name = "nombre", nullable = false)
    private String nombre;

    @Column(name = "habilitado", nullable = false)
    private Boolean habilitado;

    @Column(name = "recurso")
    private String recurso;
}
