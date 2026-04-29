package rh.api.sistema.configuracion.nomina_motor_cheques.dto;

import lombok.Data;
import rh.core.persistence.model.UsuarioRegistrado;

@Data
public class UsuarioResponseDTO {
    private Long id;
    private String nombre;
    private String rfc;

    public UsuarioResponseDTO(UsuarioRegistrado usuario) {
        this.id = usuario.getId();
        this.nombre = usuario.getNombre();
        this.rfc = usuario.getRfc();
    }
}