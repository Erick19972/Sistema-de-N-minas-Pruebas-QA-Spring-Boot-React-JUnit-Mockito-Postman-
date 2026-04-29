package rh.api.sistema.configuracion.tipo_escuela;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rh.core.persistence.model.TipoEscuelaEntity;

import java.util.List;

@CrossOrigin(origins = "${cors.allowed-origins}") 
@RestController
@RequestMapping("api/escuela/tipo-escuela")
@Tag(name = "Tipo Escuela")
public class TipoEscuelaController {

    @Autowired
    TipoEscuelaService tipoEscuelaService;

    @GetMapping("/obtener/lista-tipo-escuelas")
    @Operation(summary = "Operaci\u00f3n para obtener la lista de tipos de escuela")
    public List<TipoEscuelaEntity> obtenerListaTipoEscuelas()throws Exception{
        return tipoEscuelaService.obtenerListaTipoEscuelas();
    }

}
