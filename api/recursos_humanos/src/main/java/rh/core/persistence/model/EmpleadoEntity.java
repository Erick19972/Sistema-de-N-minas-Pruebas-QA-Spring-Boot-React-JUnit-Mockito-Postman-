package rh.core.persistence.model;

import java.util.Date;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "empleado")
public class EmpleadoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_numero_empleado")
    private Integer idNumeroEmpleado;

    @Column(name = "cedula")
    private String cedula;

    @Column(name = "anio_egreso")
    private Integer anioEgreso;

    @Column(name = "nivel_maximo_de_estudios_id")
    private String nivelMaximoDeEstudiosId;

    @Column(name = "escuela_egreso")
    private String escuelaEgreso;

    @Column(name = "area")
    private Integer area;

    @Column(name = "act_inact")
    private String actInact;

    @Column(name = "email")
    private String email;

    @Column(name = "telefono")
    private String telefono;

    @Column(name = "nss")
    private String NSS;

    @Column(name = "curp")
    private String CURP;

    @Column(name = "genero_id")
    private Integer generoId;

    @Column(name = "estado_civil_id")
    private String estadoCivilId;

    @Column(name = "filiacion_Id")
    private Integer filiacionId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_persona", referencedColumnName = "id_persona")
    private PersonaEntity persona;

    @Column(name = "folio_credencial", nullable = false) 
    private String folioCredencial;

    @Column(name = "numero_empleado")
    private String numeroEmpleado;

    @Column(name = "fecha_sep")
    private Date fechaSep;

    @Column(name = "fecha_alta")
    private Date fechaAlta;

    @Column(name = "fecha_baja")
    private Date fechaBaja;

    @Column(name = "fecha_quinquenio")
    private Date fechaQuinquenio;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_issstezac", referencedColumnName = "id_issstezac")
    private RegimenIssteZacEntity regimenIssteczac;
 
    @Column(name = "tipo_empleado")
    private String tipoEmpleado;

    @Column(name = "cuenta_clabe")
    private String cuentaClabe;

    @Column(name = "metodo_pago")
    private String metodoPago;

    @Column(name = "banco")
    private String banco;

    @Column(name = "estudios")
    private String estudios;

    @Column(name = "hik_vision_person_id")
    private Integer hikVisionPersonId;
}
