package rh.core.persistence.model;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "persona")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class PersonaEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_persona")
    private Integer idPersona;

    @Column(name = "rfc")
    private String rfc;

    @Enumerated(value = EnumType.STRING)
    @Column(name = "tipo")
    private TipoPersona tipoPersona;

    @Column(name = "nombre")
    private String nombre;

    @Column(name = "primer_apellido")
    private String primerApellido;

    @Column(name = "segundo_apellido")
    private String segundoApellido;

    @Column(name = "rfc_anterior")
    private String rfcAnterior;

    @Transient
    public String getNombreCompleto() {
        StringBuilder sb = new StringBuilder();
        if (nombre != null) {
            sb.append(nombre);
        }
        if (primerApellido != null) {
            sb.append(" ").append(primerApellido);
        }
        if (segundoApellido != null) {
            sb.append(" ").append(segundoApellido);
        }
        return sb.toString().trim();
    }
}

