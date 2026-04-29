package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import rh.api.sistema.configuracion.usuarios.payload.UsuarioRegistradoRequest;

import java.util.Date;

@Entity
@Table(name = "usuarios_registrados")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UsuarioRegistrado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private String nombre;

    @Column
    private String rfc;

    @Column
    private String contraseña;

    @Temporal(TemporalType.DATE)
    @Column(name="fecha_creacion")
    private Date fechaCreacion;

    @ManyToOne
    @JoinColumn(name = "rol_sistema_id", referencedColumnName = "id")
    private RolSistema rolSistema;

    @Column(name="empleado_id")
    private Integer empleadoId;

    @Column(name="plaza_id")
    private Integer plazaId;

    public UsuarioRegistrado(UsuarioRegistradoRequest request){

        this.id = request.getUserId();
        this.rfc = request.getRfc();
        this.contraseña = request.getContraseña();
        this.fechaCreacion = request.getFechaCreacion();
        this.nombre = request.getNombre();

        if( request.getRolSistemaId() != null ){
            RolSistema rol = new RolSistema();
            rol.setId(request.getRolSistemaId());

            setRolSistema( rol );
        }


    }

}
