package rh.api.sistema.configuracion.estructura_organizacional;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import rh.api.sistema.configuracion.estructura_organizacional.response.EstructuraOrganizacionalResponse;
import rh.core.persistence.model.EstructuraOrganizacionalEntity;

import java.io.File;
import java.io.IOException;
import java.util.List;

@CrossOrigin(origins = "${cors.allowed-origins}") 
@RestController
@RequestMapping("/api/estructura-organizacional")
@Tag(name = "Estructura Organizacional")
public class EstructuraOrganizacionalController {

    @Autowired
    EstructuraOrganizacionalService estructuraOrganizacionalService;

    @PostMapping("/guardar-estructura")
    @Operation(summary = "Operaci\u00f3n para guardar una estructura organizacional")
    public EstructuraOrganizacionalEntity guardarEstructuraOrganizacional(@RequestBody EstructuraOrganizacionalEntity request) throws Exception{
        return estructuraOrganizacionalService.guardarEstructuraOrganizacional(request);
    }

    @GetMapping("/obtener-lista/estructuras-organizacionales")
    @Operation(summary = "Operaci\u00f3n para obtener lista de estructuras organizacionales")
    public List<EstructuraOrganizacionalEntity> obtenerListaEstructurasOrganizacionales() throws Exception {
        return estructuraOrganizacionalService.obtenerListaEstructurasOrganizacionales();
    }

    @GetMapping("/obtener/estructura-por-id/{id}")
    @Operation(summary = "Operaci\u00f3n para obtener una estructura organizacional por id")
    public ResponseEntity<?> obtenerEstructuraPorId(@PathVariable final Long id) throws Exception{
        return estructuraOrganizacionalService.obtenerEstructuraPorId(id);
    }

    @GetMapping("/obtener/estructura-por-tipo/{tipo}")
    @Operation(summary = "Operaci\u00f3n para obtener una estructura organizacional por tipo")
    public EstructuraOrganizacionalEntity obtenerEstructuraPorTipo(@PathVariable final String tipo)throws Exception{
        return estructuraOrganizacionalService.obtenerEstructuraPorTipo(tipo);
    }

    @GetMapping("/obtener-lista/estructura-por-tipo/{tipo}")
    @Operation(summary = "Operaci\u00f3n para obtener lista de estructuras organizacionales por tipo")
    public List<EstructuraOrganizacionalEntity> obtenerListaEstructurasOrganizacionalesPorTipo(@PathVariable final String tipo) throws Exception{
        return estructuraOrganizacionalService.obtenerListaEstructurasOrganizacionalesPorTipo(tipo);
    }

    @PostMapping("/actualizar/estructura-organizacional")
    @Operation(summary = "Operaci\u00f3n para actualizar una estructura organizacional")
    public EstructuraOrganizacionalEntity actualizarEstructuraOrganizacional(@RequestBody EstructuraOrganizacionalEntity request) throws Exception{
        return estructuraOrganizacionalService.actualizarEstructuraOrganizacional(request);
    }

    @PostMapping("/eliminar/estructura-organizacional/{id}")
    @Operation(summary = "Operaci\u00f3n para eliminar una estructura organizacional")
    public EstructuraOrganizacionalResponse eliminarEstructuraOrganizacional(@PathVariable final Long id) throws Exception{
        return estructuraOrganizacionalService.eliminarTipoMovimiento(id);
    }

    @PostMapping("/guardar/carga-masiva/estructura-organizacional")
    @Operation(summary = "Operaci\u00f3n para guardar una carga masiva de estructura-organizacional")
    public List<EstructuraOrganizacionalEntity> guardarCargaMasivaEstructuraOrganizacional(@RequestParam("File") MultipartFile file)throws Exception {

        File tempFile = File.createTempFile("upload-", ".xlsx");
        file.transferTo(tempFile);

        return estructuraOrganizacionalService.guardarCargaMasivaEstructuraOrganizacional(tempFile);
    }
}
