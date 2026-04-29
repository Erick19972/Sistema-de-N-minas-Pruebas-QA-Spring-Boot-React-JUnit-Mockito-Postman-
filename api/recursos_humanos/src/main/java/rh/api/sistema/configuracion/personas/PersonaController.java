package rh.api.sistema.configuracion.personas;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rh.core.persistence.model.EstadoCivilEntity;

import java.util.List;

@CrossOrigin(origins = "${cors.allowed-origins}") 
@RestController
@RequestMapping("/persona")
@Tag(name = "Persona Controller")
public class PersonaController {

    @Autowired
    private PersonaService personaService;
 
    @GetMapping("/obtenerPersonaPorRfc/{rfc}")
    @Operation(summary = "Operaci\u00f3n para obtener los datos de una persona")
    public Persona obtenerPersonaPorRfc(@PathVariable final String rfc) {

        return personaService.obtenerPersonaPorRfc(rfc);
    }

    @GetMapping("/obtenerEstadoCivilPersona/{rfc}")
    @Operation(summary = "Operaci\u00f3n para obtener el estado civil de una persona")
    public String obtenerEstadoCivilPersona(@PathVariable final String rfc) {

        return personaService.obtenerEstadoCivilPersona(rfc);
    }
  
    @GetMapping("/obtenerListaEstadoCivil")
    @Operation(summary = "Operaci\u00f3n para obtener el listado de estados civiles")
    public List<EstadoCivilEntity> obtenerListaEstadoCivil() {

        return personaService.obtenerListaEstadoCivil();
    }

}
