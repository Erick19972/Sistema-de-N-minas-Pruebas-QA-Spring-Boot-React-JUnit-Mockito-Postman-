package rh.api.sistema.configuracion.tipo_tramite;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rh.core.persistence.model.TipoTramiteEntity;

import java.util.List;

@CrossOrigin(origins = "${cors.allowed-origins}") // Aplica CORS a todas las rutas dentro de este controlador
@RestController
@RequestMapping("/api/tipo-tramite")
@Tag(name = "Tipo Tramite")
public class TipoTramiteController {

    @Autowired
    TipoTramiteService service;

    @GetMapping("")
    @Operation(summary = "Operación para obtener una lista de tipos de nomina")
    public ResponseEntity<?> obtenerTipoTramite(){
        return service.obtenerTiposTramite();
    }

}
