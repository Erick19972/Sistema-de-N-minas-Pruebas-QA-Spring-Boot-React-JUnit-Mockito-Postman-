package rh.api.sistema.configuracion.documentos.DTOs;

import lombok.Data;
import java.sql.Date;

@Data
public class NotaDTO {
    private Integer id;
    private Integer tramiteEmpleadoId;
    private Integer tipoNotaId;
    private String  descripcion;
    private Boolean revisada;
    private Date    fechaCreacion;
    private Date    fechaRevision;
    private Integer usuarioRevisionId;
}
