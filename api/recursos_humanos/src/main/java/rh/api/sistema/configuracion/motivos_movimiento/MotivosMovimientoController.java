package rh.api.sistema.configuracion.motivos_movimiento;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rh.core.persistence.model.MotivosMovimientoEntity;

import java.util.List;

@CrossOrigin(origins = "${cors.allowed-origins}") 
@RestController
@RequestMapping("/api/motivos-movimiento/movimientos")
@Tag(name = "Motivos Movimiento")
public class MotivosMovimientoController {

    @Autowired
    private MotivosMovimientoService motivosMovimientoService;

    @GetMapping("/obtener/lista-motivos-movimiento")
    @Operation(summary = "Operaci\u00f3n para obtener la lista de datos de plazas y empleados")
    public List<MotivosMovimientoEntity> obtenerListaMotivosMovimiento() throws Exception{
        return motivosMovimientoService.obtenerListaMotivosMovimiento();
    }

}
