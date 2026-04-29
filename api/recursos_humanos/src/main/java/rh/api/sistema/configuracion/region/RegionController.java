package rh.api.sistema.configuracion.region;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import rh.api.sistema.configuracion.autenticacion.AuthService;
import rh.core.persistence.model.RegionEntity;

@CrossOrigin(origins = "${cors.allowed-origins}") 
@RestController
@RequestMapping("/region")
@Tag(name = "Region controller")
@Slf4j
public class RegionController {

    @Autowired
    private RegionService regionService;

  //  @Autowired
  //  private AuthService authService;

    @GetMapping("/obtenerRegionPorId/{id}")
    @Operation(summary = "Operaci\u00f3n para obtener una region por ID")
    public ResponseEntity<?> obtenerRegionPorId(
            @PathVariable final Integer id) throws Exception{
        return regionService.obtenerRegionPorId(id);
    }

    @GetMapping("/obtenerRegiones")
    @Operation(summary = "Operaci\u00f3n para obtener una lista de regiones")
    public List<RegionEntity> obtenerRegiones() throws Exception {
        return regionService.obtenerRegiones();
    }

    @GetMapping("/obtenerRegionPorOficinaId/{id}")
    @Operation(summary = "Operaci\u00f3n para obtener una region por ID")
    public ResponseEntity<?> obtenerRegionPorOficinaId(
            @PathVariable final Integer id) throws Exception{
        return regionService.obtenerRegionPorOficinaId(id);
    }

}
