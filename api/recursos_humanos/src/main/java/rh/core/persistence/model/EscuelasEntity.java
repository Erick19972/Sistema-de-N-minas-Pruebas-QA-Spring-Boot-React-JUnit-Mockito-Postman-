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
@Table(name = "escuelas")
public class EscuelasEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "supervision_id")
    private Long supervisionId;

    @Column(name = "tipo_escuela_id")
    private Long tipoEscuelaId;

    @Column(name = "numero_alumnos")
    private Integer numeroAlumnos;

    @Column(name = "numero_grupos")
    private Integer numeroGrupos;

    @Column(name = "nombre_escuela")
    private String nombreEscuela;

    @Column(name = "servicio_educativo")
    private Integer servicioEducativo;

    @Column(name = "estatus_escuela")
    private Integer estatusEscuela;

    @Column(name = "numero_region_educativa")
    private String numeroRegionEducativa;

    @Column(name = "numero_zona_escolar")
    private String numeroZonaEscolar;

    @Column(name = "clave_ct_region_educativa")
    private String claveCtRegionEducativa;

    @Column(name = "clave_ct_supervision")
    private String claveCtSupervision;

    @Column(name = "nombre_municipio")
    private String nombreMunicipio;

    @Column(name = "nombre_localidad")
    private String nombreLocalidad;

    @Column(name = "sistema_ct")
    private Integer sistemaCT;

    @Column(name = "id_tipo_centro")
    private Long idTipoCentro;
}
