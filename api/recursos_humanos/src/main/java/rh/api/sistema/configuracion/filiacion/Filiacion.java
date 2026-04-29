package rh.api.sistema.configuracion.filiacion;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;

@Getter
@Setter
@ToString
public class Filiacion {

    private Integer id;

    private String estadoNom;

    private String nomMunicipio;

    private String nomLocalidad;

    private String nombrePadre;

    private String separaPadre;

    private String nombreMadre;

    private String separaMadre;

    private String actaNum;

    private Integer actaAnio;

    private String actaFoja;

    private String actaLlibro;

    private String cartillaNum;

    private String cartillaClase;

    private String nombreConyuge;

    private String separaConyuge;

    private String doctoMigratorio;

    private LocalDate fecha;

    private String lugar;

    private String referPari1;

    private String domiParo1;

    private String lugarPari1;

    private String telPari1;

    private String referPari2;

    private String domiParo2;

    private String lugarPari2;

    private String telPari2;

    private String referAmi1;

    private String domAmi1;

    private String lugarAmi1;

    private String telAmi1;

    private String referAmi2;

    private String domAmi2;

    private String lugarAmi2;

    private String telAmi2;

    private String color;

    private String pelo;

    private String frente;

    private String cejas;

    private String ojos;

    private String nariz;

    private String boca;

    private Double estatura;

    private String sePartVisible;

    private String documento;

    private String cedula;

    private String nomEstadoDom;

    private String nomMunicipioDom;

    private String nomLocalidadDom;

    private Integer folio;

    private LocalDate fechaExpedicion;

    private String lugarNacimiento;

    private String numeroExterior;

    private String numeroInterior;

    private String cp;

    private String lugarDomicilio;

    private String poblacion;

    private String rfc;

    private String nombre;

    private String tipo_persona;

    private String telefono;

    private String correo_electronico;

}
