package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tipo_empleado") // Nombre de la tabla en la BD
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TipoEmpleadoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // ID autoincremental
    @Column(name = "id", nullable = false, unique = true)
    private Long id;

    @Column(name = "clave_federal", nullable = false, length = 10, unique = true)
    private String claveFederal;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;
    
}
