package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "filiacion")
public class FiliacionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "estado_nom")
    private String estadoNom;

    @Column(name = "nom_municipio")
    private String nomMunicipio;

    @Column(name = "nom_localidad")
    private String nomLocalidad;

    @Column(name = "nombre_padre")
    private String nombrePadre;

    @Column(name = "nombre_madre")
    private String nombreMadre;

    @Column(name = "acta_num")
    private String actaNum;

    @Column(name = "acta_anio")
    private Integer actaAnio;

    @Column(name = "acta_foja")
    private String actaFoja;

    @Column(name = "acta_llibro")
    private String actaLlibro;

    @Column(name = "cartilla_num")
    private String cartillaNum;

    @Column(name = "cartilla_clase")
    private String cartillaClase;

    @Column(name = "nombre_conyuge")
    private String nombreConyuge;

    @Column(name = "docto_migratorio")
    private String doctoMigratorio;

    @Column(name = "fecha")
    private LocalDate fecha;

    @Column(name = "lugar")
    private String lugar;

    @Column(name = "refer_pari_1")
    private String referPari1;

    @Column(name = "domi_pari_1")
    private String domiPari1;

    @Column(name = "lugar_pari_1")
    private String lugarPari1;

    @Column(name = "tel_pari_1")
    private String telPari1;

    @Column(name = "refer_pari_2")
    private String referPari2;

    @Column(name = "domi_pari_2")
    private String domiPari2;

    @Column(name = "lugar_pari_2")
    private String lugarPari2;

    @Column(name = "tel_pari_2")
    private String telPari2;

    @Column(name = "refer_ami_1")
    private String referAmi1;

    @Column(name = "dom_ami_1")
    private String domAmi1;

    @Column(name = "lugar_ami_1")
    private String lugarAmi1;

    @Column(name = "tel_ami_1")
    private String telAmi1;

    @Column(name = "refer_ami_2")
    private String referAmi2;

    @Column(name = "dom_ami_2")
    private String domAmi2;

    @Column(name = "lugar_ami_2")
    private String lugarAmi2;

    @Column(name = "tel_ami_2")
    private String telAmi2;

    @Column(name = "color")
    private String color;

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

    @Column(name = "estatura")
    private Double estatura;

    @Column(name = "se_part_visible")
    private String sePartVisible;

    @Column(name = "documento")
    private String documento;

    @Column(name = "cedula")
    private String cedula;

    @Column(name = "nom_estado_dom")
    private String nomEstadoDom;

    @Column(name = "nom_municipio_dom")
    private String nomMunicipioDom;

    @Column(name = "nom_localidad_dom")
    private String nomLocalidadDom;

    @Column(name = "fecha_expedicion")
    private LocalDate fechaExpedicion;

    @Column(name = "lugar_nacimiento")
    private String lugarNacimiento;

    @Column(name = "numero_exterior")
    private String numeroExterior;

    @Column(name = "numero_interior")
    private String numeroInterior;

    @Column(name = "cp")
    private String cp;

    @Column(name = "lugar_domicilio")
    private String lugarDomicilio;

    @Column(name = "poblacion")
    private String poblacion;

    @Column(name = "rfc")
    private String rfc;

    @Column(name = "tipo_persona")
    private String tipoPersona;

    @Column(name = "telefono")
    private String telefono;

    @Column(name = "correo_electronico")
    private String correoElectronico;

    @Column(name = "nombre")
    private String nombre;

    @Column(name = "apellido_paterno")
    private String apellidoPaterno;

    @Column(name = "apellido_materno")
    private String apellidoMaterno;

    @Column(name = "numero_documento_migratorio")
    private String numeroDocumentoMigratorio;

    @Column(name = "numero_expediente")
    private String numeroExpediente;

    @Column(name = "calidad_migratoria")
    private String calidadMigratoria;

    @Column(name = "plazo_ampara_permanencia_pais")
    private String plazoAmparaPermanenciaPais;

    @Column(name = "año_acta_nacimiento")
    private String anoActaNacimiento;

    @Column(name = "forma_pago")
    private String formaPago;

    @Column(name = "numero_cuenta")
    private String numeroCuenta;
}
