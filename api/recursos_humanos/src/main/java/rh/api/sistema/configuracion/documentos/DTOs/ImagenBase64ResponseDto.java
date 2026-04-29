package rh.api.sistema.configuracion.documentos.DTOs;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ImagenBase64ResponseDto {
    private Integer id;
    private String filename;
    private String base64Image;
}
