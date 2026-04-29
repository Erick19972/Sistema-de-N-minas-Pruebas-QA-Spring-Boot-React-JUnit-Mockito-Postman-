package rh.api.sistema.configuracion.tipos_indicencias;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.parameters.RequestBody;
import jakarta.validation.Valid;

@RestController
@RequestMapping("sistema/configuracion/tiposIncidencia")
public class TipoIncidenciaController {
    

    @Autowired
    private TipoIncidenciaService tipoIncidenciaService;

    @PostMapping("agregarTipoIncidencia")
    public Integer agregarTipoIncidencia(@Valid @RequestBody AgregarTipoIncidencia agregarTipoIncidencia)  {

        return tipoIncidenciaService.agregartTipoIncidencia(agregarTipoIncidencia);
    }

    @GetMapping("obtenerTipoIncidencia")
    public TipoIndicencia obtenerTipoIndicencia(Integer idTipoIncidencia) {
        return null;
    }
}
