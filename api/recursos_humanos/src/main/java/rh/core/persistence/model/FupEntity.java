package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.sql.Date;
import java.time.LocalDate;

@Entity
@Table(name = "fup")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class FupEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "rfc")
    private String rfc;

    @Column(name = "id_tramite_empleado")
    private Integer idTramiteEmpleado;

    @Column(name = "region")
    private String region;

    @Column(name = "tipo_nomina")
    private String tipoNomina;

    @Column(name = "asignacion_percibo_reduccion_concepto")
    private String asignacionPerciboReduccionConcepto;

    @Column(name = "asignacion_percibo_reduccion_importe")
    private String asignacionPerciboReduccionImporte;

    @Column(name = "compensacion_partida")
    private String compensacionPartida;

    @Column(name = "compensacion_total")
    private Double compensacionTotal;

    @Column(name = "compensacion_impuesto")
    private Double compensacionImpuesto;

    @Column(name = "compensacion_total_a_pagar")
    private Double compensacionTotalAPagar;

    @Column(name = "compensacion_desde")
    private  String compensacionDesde;

    @Column(name = "compensacion_hasta")
    private String compensacionHasta;

    @Column(name = "observaciones")
    private String observaciones;

    @Column(name = "fecha")
    private Date fecha;

    @Column(name = "descripcion_puesto_o_categoria")
    private String descripcionPuestoOCategoria;

    @Column(name = "nuevo_centro_de_trabajo")
    private String nuevoCentroDeTrabajo;

    @Column(name = "estatus")
    private Integer status;

    @Column(name = "cumple_reglas")
    private Boolean cumpleReglas;

    @Column(name = "empleado_id")
    private Integer empleadoId;

    @Column(name = "nombre")
    private String nombre;

    @Column(name = "apellido_paterno")
    private String primerApellido;

    @Column(name = "apellido_materno")
    private String segundoApellido;

    @Column(name = "quincena")
    private String quincena;

    @Column(name = "nss")
    private String nss;

    @Column(name = "nivel_maximo_de_estudios")
    private String nivelMaximoDeEstudios;

    @Column(name = "antiguedad")
    private String antiguedad;

     @Column(name = "nivel")
    private String nivel; // ✅ Campo agregado correctamente
}