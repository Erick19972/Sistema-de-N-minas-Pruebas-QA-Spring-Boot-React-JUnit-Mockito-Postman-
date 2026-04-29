package rh.core.persistence.model;

import java.util.Date;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "tipos_nomina")
public class TipoNominaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "tipo_nomina", nullable = false)
    private String tipoNomina;

    @Column(name = "habilitado")
    private Integer habilitado;

    @Column(name = "descripcion")
    private String descripcion;

    @Column(name = "id_nomina")
    private Integer idNomina;

    @Column(name = "ciclo_calculo")
    private Integer cicloCalculo;

    @Column(name = "ciclo_nomina")
    private String cicloNomina;

    @Column(name = "clave_interna")
    private String claveInterna;

    @Temporal(TemporalType.DATE)
    @Column(name = "fecha_fin")
    private Date fechaFin;

    @Temporal(TemporalType.DATE)
    @Column(name = "fecha_inicio")
    private Date fechaInicio;

    @Column(name = "estatus")
    private Integer estatus;

    @Column(name = "tipo")
    private String tipo;

    @Column(name = "tomar_incidencias")
    private Boolean tomarIncidencias;

    @Column(name = "tomar_todos_conceptos")
    private Boolean tomarTodosConceptos;

    @Column(name = "seleccionar_conceptos")
    private Boolean seleccionarConceptos;
}
