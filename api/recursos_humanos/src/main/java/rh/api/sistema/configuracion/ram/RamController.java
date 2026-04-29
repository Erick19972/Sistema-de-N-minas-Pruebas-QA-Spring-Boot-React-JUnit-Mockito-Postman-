package rh.api.sistema.configuracion.ram;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rh.core.persistence.model.RamEntity;

import java.util.List;

@CrossOrigin(origins = "${cors.allowed-origins}") 
@RestController
@RequestMapping("/api/relacion/ram")
@Tag(name = "Ram")
public class RamController {

    @Autowired
    private RamService ramService;
   
    @PostMapping("/guardar-ram")
    @Operation(summary = "Operaci\u00f3n para guardar la ram")
    public ResponseEntity <?> guardarRam(@RequestBody RamEntity request) throws Exception{
        return ramService.guardarRam(request);
    }
   
    @GetMapping("/obtener/lista-rams")
    @Operation(summary = "Operaci\u00f3n para obtener la lista de rams")
    public List<RamDataProjection> obtenerListaRams()throws Exception{
        return ramService.obtenerListaRams();
    }
    
    @GetMapping("/obtener-ram/{id}")
    @Operation(summary = "Operaci\u00f3n para obtener la ram por id")
    public RamEntity obtenerRamPorId(@PathVariable final Long id) throws Exception{
        return ramService.obtenerRamPorId(id);
    }
   
    @GetMapping("/obtener/ram-data/{id}")
    @Operation(summary = "Operaci\u00f3n para obtener la ram por id")
    public RamDataProjection obtenerRamDataPorId(@PathVariable final Long id) throws Exception{
        return ramService.obtenerRamDataPorId(id);
    }
   
    @PostMapping("/actualizar-ram")
    @Operation(summary = "Operaci\u00f3n para actualizar la ram")
    public ResponseEntity<?> actualizarRam(@RequestBody RamEntity request) throws Exception{
        return ramService.actualizarRam(request);
    }
  
    @PostMapping("/eliminar-ram/{id}")
    @Operation(summary = "Operaci\u00f3n para eliminar una ram")
    public ResponseEntity<?> eliminarRam(@PathVariable final Long id)throws Exception{
        return ramService.eliminarRam(id);
    }

}
