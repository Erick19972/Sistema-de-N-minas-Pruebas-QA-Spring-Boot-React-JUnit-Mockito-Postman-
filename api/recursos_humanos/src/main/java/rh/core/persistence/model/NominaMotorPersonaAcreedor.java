package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "nomina_motor_persona_acreedor")
public class NominaMotorPersonaAcreedor {

    @Id
    @Column(name = "id_persona_acreedor")
    private Integer idPersonaAcreedor;

    private String rfc;
    private String nombre;
    
    @Column(name = "apellido_paterno")
    private String apellidoPaterno;

    @Column(name = "apellido_materno")
    private String apellidoMaterno;
}
