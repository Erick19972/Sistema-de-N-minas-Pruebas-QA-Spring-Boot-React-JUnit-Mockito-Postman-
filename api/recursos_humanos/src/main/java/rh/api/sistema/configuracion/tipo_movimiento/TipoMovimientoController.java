package rh.api.sistema.configuracion.tipo_movimiento;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rh.api.sistema.configuracion.motivos_movimiento.MotivosMovimientoService;
import rh.core.persistence.model.MotivosMovimientoEntity;
import rh.core.persistence.model.TipoMovimientoEntity;

import java.util.List;

@CrossOrigin(origins = "${cors.allowed-origins}") 
@RestController
@RequestMapping("/api/tipo-movimiento")
@Tag(name = "Tipo Movimiento")
public class TipoMovimientoController {

    @Autowired
    private TipoMovimientoService movimientoService;

    @Autowired
    private MotivosMovimientoService motivosMovimientoService;

    @GetMapping("")
    @Operation(summary = "Operación para obtener una lista de tipos de movimientos")
    public List<TipoMovimientoEntity> obtenerTodosTiposMovimientos()throws Exception{
        return movimientoService.obtenerTiposMovmientos();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Operación para obtener un tipo de movimiento")
    public ResponseEntity<?> obtenerTipoMovimientoPorId(@PathVariable String id) throws Exception{
        return movimientoService.obtenerTipoMovimiento(id);
    }

    @GetMapping("/{tipoMovId}/motivos-movimiento")
    @Operation(summary = "Operación para obtener lista de motivos dado un tipo de movimiento")
    public List<MotivosMovimientoEntity> obtenerListaMotivosMovimiento(@PathVariable String tipoMovId) throws Exception{
        return motivosMovimientoService.obtenerListaMotivosMovimientoPorTipo(tipoMovId);
    }

    @PostMapping("/guardar-movimiento")
    @Operation(summary = "Operaci\u00f3n para guardar o actualizar un tipo de movimiento")
    public TipoMovimientoEntity guardarTipoMovimiento(@RequestBody TipoMovimientoEntity request) throws Exception{
        return movimientoService.guardarTipoMovimiento(request);
    }
   
    @PostMapping("/actualizar-movimiento")
    @Operation(summary = "Operación para actualizar un tipo de movimiento")
    public TipoMovimientoEntity actualizarTipoMovimiento(@RequestBody TipoMovimientoEntity request)throws Exception{
        return movimientoService.actualizarTipoMovimiento(request);
    }
   
    @GetMapping("/obtener/lista-movimientos")
    @Operation(summary = "Operación para obtener una lista de tipos de movimientos")
    public List<TipoMovimientoEntity> obtenerTiposMovimientos()throws Exception{
        return movimientoService.obtenerTiposMovmientos();
    }
   
    @GetMapping("/obtener-movimiento/{id}")
    @Operation(summary = "Operación para obtener un tipo de movimiento")
    public ResponseEntity<?> obtenerTipoMovimiento(@PathVariable String id) throws Exception{
        return movimientoService.obtenerTipoMovimiento(id);
    }

    @PostMapping("/eliminar-movimiento/{id}")
    @Operation(summary = "Operación eliminar un tipo de movimiento")
    public ResponseEntity<?> eliminarTipoMovimiento(@PathVariable String id){
        return movimientoService.elimiarTipoMovimiento(id);
    }
}
