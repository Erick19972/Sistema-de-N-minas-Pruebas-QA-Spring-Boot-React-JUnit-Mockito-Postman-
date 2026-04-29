package rh.api.sistema.configuracion.codigos_nombramientos;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("sistema/configuracion/codigosNombramientos")
public class CodigoNombramientoController {
    
    @Autowired
    private CodigoNombramientoService codigoNombramientoService;

    @GetMapping("obtenerLista")
    public List<CodigoNombramiento> obtenerLista() {
        return codigoNombramientoService.obtenerLista();
    }
}
