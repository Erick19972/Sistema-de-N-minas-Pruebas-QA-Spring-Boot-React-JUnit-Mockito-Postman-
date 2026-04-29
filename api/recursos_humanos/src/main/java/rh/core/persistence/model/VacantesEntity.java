package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Entity
@Table(name = "th_vacantes")
@Getter
@Setter
public class VacantesEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "rfc")
    private String rfc;

    @Column(name = "puesto")
    private String puesto;

    @Column(name = "categoria")
    private String categoria;

    @Column(name = "clave_federal")
    private String claveFederal;

    @Column(name = "numero_empleado")
    private String numeroEmpleado;

    @Column(name = "fecha_baja")
    private Date fechaBaja;

    @Column(name = "tipo_baja")
    private String tipoBaja;

    @Column(name = "cct")
    private String cct;

    @Column(name = "plaza_presupuestal")
    private String plazaPresupuestal;

    @Column(name = "tipo_nomina")
    private String tipoNomina;

    @Column(name = "estatus")
    private String estatus;

    @Column(name = "fecha_cierre")
    private Date fechaCierre;

    @Column(name = "fecha_inicio_labor")
    private Date fechaInicioLabor;

    @Column(name = "tipo_personal")
    private String tipoPersonal;

    @Column(name = "estado_tramite")
    private Integer estadoTramite;
}
