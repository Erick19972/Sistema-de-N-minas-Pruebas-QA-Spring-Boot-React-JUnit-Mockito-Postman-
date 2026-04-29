package rh.api.sistema.configuracion.documentos.DTOs;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class ImagenSistemaResponseDto {
    private Integer id;
    private String path;
    private LocalDateTime fechaCarga;
    private Integer tipoUsoId;
    private Integer usuarioId;
    private Boolean habilitado;
    private String titulo;
    private String descripcion;
    private Boolean esLink;
    private String urlLink;
}
