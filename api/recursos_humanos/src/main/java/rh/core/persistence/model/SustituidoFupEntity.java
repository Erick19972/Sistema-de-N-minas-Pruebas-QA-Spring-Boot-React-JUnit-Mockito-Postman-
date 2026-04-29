package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Setter
@Getter
@Table(name = "sustituido_fup")
public class SustituidoFupEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_sustituido")
    private Integer idSustituido;

    @Column(name = "fup_id")
    private Long fupId;

    @Column(name = "numero_empleado")
    private Integer numeroEmpleado;

    @Column(name = "tipo_nomina")
    private String tipoNomina;

    @Column(name = "rfc")
    private String rfc;

    @Column(name = "curp")
    private String curp;

    @Column(name = "primer_apellido")
    private String primerApellido;

    @Column(name = "segundo_apellido")
    private String segundoApellido;

    @Column(name = "nombre")
    private String nombre;

    @Column(name = "motivo")
    private String motivo;

    @Column(name = "desde")
    private String desde;

    @Column(name = "hasta")
    private String hasta;

}
