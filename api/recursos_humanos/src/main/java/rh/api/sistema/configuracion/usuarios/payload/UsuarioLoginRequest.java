package rh.api.sistema.configuracion.usuarios.payload;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UsuarioLoginRequest {

    public String rfc;
    public String contrasena;
}
