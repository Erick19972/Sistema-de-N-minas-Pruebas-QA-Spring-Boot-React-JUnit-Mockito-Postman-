package rh.api.sistema.configuracion.genero;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rh.core.persistence.model.GeneroEntity;

import java.util.List;

@CrossOrigin(origins = "${cors.allowed-origins}") 
@RestController
@RequestMapping("/genero")
@Tag(name = "Genero")
@Slf4j
public class GeneroController {

    @Autowired
    private GeneroService generoService;


    @GetMapping("/obtenerGeneros")
    @Operation(summary = "Operaci\u00f3n para obtener la lista de generos")
    public List<GeneroEntity> obtenerGeneros() throws Exception {
        return generoService.obtenerGeneros();
    }

}
