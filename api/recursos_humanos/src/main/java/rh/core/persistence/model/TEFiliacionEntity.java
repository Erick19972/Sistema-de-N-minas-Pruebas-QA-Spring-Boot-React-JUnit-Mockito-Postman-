package rh.core.persistence.model;

import lombok.Data;
import jakarta.persistence.*;
import java.util.Date;

@Data
@Entity
@Table(name = "te_filiacion", schema = "public")
public class TEFiliacionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "rfc", unique = true)
    private String rfc;

    /*@ManyToOne
    @JoinColumn(name = "id_tipo_tramite", referencedColumnName = "id", insertable = false, updatable = false)
    private TipoTramiteEntity tipoTramite;*/
    @Column
    private Integer tipoTramiteId;

    @Column(name = "telefono")
    private String telefono;

    @Column(name = "primer_apellido")
    private String primerApellido;

    @Column(name = "segundo_apellido")
    private String segundoApellido;

    @Column(name = "nombre")
    private String nombre;

    @Column(name = "curp", length = 18, unique = true)
    private String curp;

    @Column(name = "estado_civil")
    private String estadoCivil;

    @Column(name = "nombre_conyuge")
    private String nombreConyuge;

    @Column(name = "calle")
    private String calle;

    @Column(name = "numero_exterior")
    private String numeroExterior;

    @Column(name = "numero_interior")
    private String numeroInterior;

    @Column(name = "colonia")
    private String colonia;

    @Column(name = "poblacion")
    private String poblacion;

    @Column(name = "municipio")
    private String municipio;

    @Column(name = "codigo_postal", length = 5)
    private String codigoPostal;

    @Column(name = "entidad_federativa")
    private String entidadFederativa;

    @Column(name = "fecha_nacimiento")
    @Temporal(TemporalType.DATE)
    private Date fechaNacimiento;

    @Column(name = "lugar_nacimiento")
    private String lugarNacimiento;

    @Column(name = "poblacionnac")
    private String poblacionNacimiento;

    @Column(name = "municipionac")
    private String municipioNacimiento;

    @Column(name = "estadonac")
    private String estadoNacimiento;

    @Column(name = "acta_numero")
    private Integer actaNumero;

    @Column(name = "ano_registro")
    private Integer anoRegistro;

    @Column(name = "foja")
    private Integer foja;

    @Column(name = "libro")
    private Integer libro;

    @Column(name = "nombre_padre")
    private String nombrePadre;

    @Column(name = "padre_finado")
    private Boolean padreFinado = false;

    @Column(name = "nombre_madre")
    private String nombreMadre;

    @Column(name = "madre_finado")
    private Boolean madreFinado = false;

    @Column(name = "numero_cartilla")
    private String numeroCartilla;

    @Column(name = "estatus_cartilla")
    private String estatusCartilla;

    @Column(name = "numero_documento_migratorio")
    private String numeroDocumentoMigratorio;

    @Column(name = "numero_expediente")
    private String numeroExpediente;

    @Column(name = "calidad_migratoria")
    private String calidadMigratoria;

    @Column(name = "ciudad")
    private String ciudad;

    @Column(name = "estado")
    private String estado;

    @Column(name = "fecha_registro")
    @Temporal(TemporalType.DATE)
    private Date fechaRegistro;

    @Column(name = "numero_registro", unique = true)
    private String numeroRegistro;

    @Column(name = "estatura")
    private Integer estatura;

    @Column(name = "pigmentacion")
    private String pigmentacion;

    @Column(name = "pelo")
    private String pelo;

    @Column(name = "frente")
    private String frente;

    @Column(name = "cejas")
    private String cejas;

    @Column(name = "ojos")
    private String ojos;

    @Column(name = "nariz")
    private String nariz;

    @Column(name = "boca")
    private String boca;

    @Column(name = "senas_visibles")
    private String senasVisibles;

    @Column(name = "nombre_conocido_1")
    private String nombreConocido1;

    @Column(name = "domicilio_conocido_1")
    private String domicilioConocido1;

    @Column(name = "lugar_conocido_1")
    private String lugarConocido1;

    @Column(name = "telefono_conocido_1")
    private String telefonoConocido1;

    @Column(name = "nombre_conocido_2")
    private String nombreConocido2;

    @Column(name = "domicilio_conocido_2")
    private String domicilioConocido2;

    @Column(name = "lugar_conocido_2")
    private String lugarConocido2;

    @Column(name = "telefono_conocido_2")
    private String telefonoConocido2;

    @Column(name = "nombre_familiar_1")
    private String nombreFamiliar1;

    @Column(name = "domicilio_familiar_1")
    private String domicilioFamiliar1;

    @Column(name = "lugar_familiar_1")
    private String lugarFamiliar1;

    @Column(name = "telefono_familiar_1")
    private String telefonoFamiliar1;

    @Column(name = "nombre_familiar_2")
    private String nombreFamiliar2;

    @Column(name = "domicilio_familiar_2")
    private String domicilioFamiliar2;

    @Column(name = "lugar_familiar_2")
    private String lugarFamiliar2;

    @Column(name = "telefono_familiar_2")
    private String telefonoFamiliar2;

    @Column(name = "metodo_pago")
    private String metodoPago;

    @Column(name = "cuenta_clabe")
    private String cuentaClabe;

    @Column(name = "banco")
    private String banco;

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

    @Column(name = "nss")
    private String nss;

    @Column(name = "genero_id")
    private Integer generoId;

    @Column(name = "estado_civil_id")
    private String estadoCivilId;

    @Column(name = "folio_credencial")
    private String folioCredencial;

    @Column(name = "fecha_inicio")
    @Temporal(TemporalType.DATE)
    private Date fechaInicio;

    @Column(name = "fecha_fin")
    @Temporal(TemporalType.DATE)
    private Date fechaFin;

    @Column(name = "usuarioResponsableFiliacion")
    private String usuarioResponsableFiliacion;




    public TEFiliacionEntity(){}

    public TEFiliacionEntity(String rfc, String curp, String nombre, String paterno, String materno, int genero) {
        this.rfc = rfc;
        this.curp = curp;
        this.nombre = nombre;
        this.primerApellido = paterno;
        this.segundoApellido = materno;
        this.estadoCivil = "Casado(a)";
        this.generoId = genero;
    }



    /*@ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_tipo_empleado", referencedColumnName = "id")
    private TipoEmpleadoEntity idTipoEmpleado;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_persona", referencedColumnName = "id_persona")
    private PersonaEntity idPersona;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_tramite_empleado", referencedColumnName = "id")
    private TramiteEmpleadoEntity idTramiteEmpleado;*/
}
