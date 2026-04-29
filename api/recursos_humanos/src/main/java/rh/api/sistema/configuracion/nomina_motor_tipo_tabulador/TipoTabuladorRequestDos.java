package rh.api.sistema.configuracion.nomina_motor_tipo_tabulador;

import lombok.Data;

@Data
public class TipoTabuladorRequestDos {
    private Integer id;
    private Integer tipoId;
    private String nombre;

    private Integer desde;
    private Integer hasta;

    private Boolean isActivo;
    private String descripcion;

    // 👇 nuevo
    private Integer usuarioIdCreacion; // (se mapea a usuario_id_carga en la entidad)

}