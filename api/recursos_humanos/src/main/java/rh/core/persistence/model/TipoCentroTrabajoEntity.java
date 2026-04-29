package rh.core.persistence.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@Entity
@Table(name = "tipo_centro_trabajo")
public class TipoCentroTrabajoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_tipo_centro")
    private Long idTipoCentroTrabajo;

    @Column(name = "nivel_educativo")
    private String nivelEducativo;

    @Column(name = "modalidad")
    private String modalidad;

    @Column(name = "alumnos_x_grupo")
    private Integer alumnosXGrupo;

    @Column(name = "oficina_central_id")
    private Integer oficinaCentralId;

    @Column(name = "region_id")
    private Integer regionId;

    @Column(name = "supervision_id")
    private Integer supervisionId;

    @Column(name = "escuela_id")
    private Integer escuelaId;
    
    @Column(name = "clave_ct")
    private String claveCT;

}
