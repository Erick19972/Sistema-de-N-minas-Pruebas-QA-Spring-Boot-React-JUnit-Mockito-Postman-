package rh.api.sistema.configuracion.orden_presentacion;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import rh.core.persistence.model.TramiteEmpleadoEntity; // Asegúrate que el import sea desde el paquete correcto

@Getter
@Setter
@Entity
@Table(name = "te_orden_presentacion_docentes")
public class OrdenDocente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idOrdenDocente;

    // Clave foránea hacia tramite_empleado
    /*@ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_tramite_empleado", referencedColumnName = "id")
    private TramiteEmpleadoEntity tramiteEmpleado; */

    @Column(name = "id_tramite_empleado")
    private Integer idTramiteEmpleado;

    @Column(name = "categoria")
    private String categoria;

    @Column(name = "ciclo_escolar")
    private String cicloEscolar;

    @Column(name = "clave_ct")
    private String claveCT;

    @Column(name = "clave_presupuestal")
    private String clavePresupuestal;

    @Column(name = "convocatoria")
    private String convocatoria;

    @Column(name = "derivado_del")
    private String derivadoDel;

    @Column(name = "director")
    private String director;

    @Column(name = "efectos")
    private String efectos;

    @Column(name = "fecha")
    private String fecha;

    @Column(name = "fecha_registro")
    private String fechaRegistro;

    @Column(name = "forma")
    private String forma;

    @Column(name = "fundamento")
    private String fundamento;

    @Column(name = "localidad")
    private String localidad;

    @Column(name = "motivo")
    private String motivo;

    @Column(name = "motivo_recurso")
    private String motivoRecurso;

    @Column(name = "motivo_sustitucion")
    private String motivoSustitucion;

    @Column(name = "municipio")
    private String municipio;

    @Column(length = 25)
    private String nivel;

    @Column(length = 25)
    private String nombramiento;

    @Column(name = "nombre_docente")
    private String nombreDocente;

    @Column(name = "nombre_favor")
    private String nombreFavor;

    @Column(name = "nombre_nuevo_ct")
    private String nombreNuevoCT;

    @Column(name = "nuevo_centro_trabajo")
    private String nuevoCentroTrabajo;

    @Column(name = "nuevo_ct")
    private String nuevoCT;

    @Column(name = "observaciones")
    private String observaciones;

    @Column
    private String origen;

    @Column(name = "origen_vacante")
    private String origenVacante;

    @Column(name = "presente")
    private String presente;

    @Column(length = 25)
    private String proceso;

    @Column(name = "recurso")
    private String recurso;

    @Column(name = "region")
    private String region;

    @Column(length = 13)
    private String rfc;

    @Column(name = "sustituye_a")
    private String sustituyeA;

    @Column(name = "titular_vacante")
    private String titularVacante;

    @Column(name = "zona")
    private String zona;

    @Column(name = "has_nombramiento")
    private Boolean hasNombramiento;

    @Column(name = "motivo1")
    private String motivo1;

    @Column(name = "motivo2")
    private String motivo2;

    @Column(name = "sustituye")
    private String sustituye;

    @Transient
    private String textoEncabezado;

    @Column (name="centroTrabajoProcedencia")
    private String centroTrabajoProcedencia;

    @Column (name="autoridadSuperior")
    private String autoridadSuperior;

}
