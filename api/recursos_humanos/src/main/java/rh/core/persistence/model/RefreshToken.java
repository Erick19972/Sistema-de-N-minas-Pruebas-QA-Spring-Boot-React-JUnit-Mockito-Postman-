package rh.core.persistence.model;



import java.time.Instant;
import java.util.Date;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "token_seguridad")
public class RefreshToken {
    

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_usuario", referencedColumnName = "id")
    private UsuarioRegistrado usuario;

    @Column(name="token")
    private String token;

    @Column(name="fecha_vencimiento")
    private Instant  expiryDate;


}
