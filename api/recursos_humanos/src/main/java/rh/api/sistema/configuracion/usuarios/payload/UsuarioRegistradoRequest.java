package rh.api.sistema.configuracion.usuarios.payload;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UsuarioRegistradoRequest {

    private Long userId;

    private String nombre;

    private String rfc;

    private String contraseña;

    private Date fechaCreacion;

    private Long rolSistemaId;

}
