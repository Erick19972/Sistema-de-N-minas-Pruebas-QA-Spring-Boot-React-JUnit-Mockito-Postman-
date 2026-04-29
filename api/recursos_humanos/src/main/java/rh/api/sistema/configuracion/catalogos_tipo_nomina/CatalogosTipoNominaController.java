package rh.api.sistema.configuracion.catalogos_tipo_nomina;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import rh.core.persistence.model.MotorNominaCategoriaCatEntity;
import rh.core.persistence.model.MotorNominaClaveFederalCatEntity;
import rh.core.persistence.model.MotorNominaPuestoCatEntity;

import java.util.List;


@CrossOrigin(origins = "${cors.allowed-origins}") 
@RestController
@RequestMapping("/catalogos-tipo-nomina")
@Tag(name = "Catalogos tipo nomina")
@Slf4j
public class CatalogosTipoNominaController {

    @Autowired
    private CatalogosTipoNominaService catTipoNominaService;

    @GetMapping("/cat-tipo-categoria")
    @Operation(summary = "Operación para obtener una lista de los catalogos tipo categoria")
    public List<MotorNominaCategoriaCatEntity> catTipoCategoria()throws Exception{
        return catTipoNominaService.obtenerCatTipoCategoria();
    }

    @GetMapping("/cat-tipo-clave")
    @Operation(summary = "Operación para obtener una lista de los catalogos tipo cavle federal")
    public List<MotorNominaClaveFederalCatEntity> catTipoClaveFederal() throws Exception{
        return catTipoNominaService.obtenerCatTipoClaveFederal();
    }

    @GetMapping("/cat-tipo-puesto")
    @Operation(summary = "Operación para obtener una lista de los catalogos tipo puesto")
    public List<MotorNominaPuestoCatEntity> catTipoPuestos()throws Exception{
        return catTipoNominaService.obtenerCatTipoPuestos();
    }
}
