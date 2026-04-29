package rh.api.sistema.configuracion.nomina_periocidad_pago;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rh.core.persistence.model.NominaPeriocidadPagoEntity;

import java.util.List;

@CrossOrigin(origins = "${cors.allowed-origins}") 
@RestController
@RequestMapping("/api/nomina-perocidad-pago")
@Tag(name = "Nomina Peoricad Pago")
@Slf4j
public class NominaPeriocidadPagoController {

    @Autowired
    private NominaPeriocidadPagoService nominaPeriocidadPagoService;

    @PostMapping("/guardar-nomina-perocidad-pago")
    @Operation(summary = "Operaci\u00f3n para guardar o actualizar un periodo de pago")
    public NominaPeriocidadPagoEntity guardarNominaPeriocidadPago(@RequestBody NominaPeriocidadPagoEntity request) throws Exception{
        return nominaPeriocidadPagoService.guardarNominaPeriocidadPago(request);
    }

    @PostMapping("/actualizar-nomina-perocidad-pago")
    @Operation(summary = "Operación para actualizar periodo pago")
    public NominaPeriocidadPagoEntity actualizarNominaPeriocidadPago(@RequestBody NominaPeriocidadPagoEntity request)throws Exception{
        return nominaPeriocidadPagoService.actualizarNominaPeriocidadPago(request);
    }

    @GetMapping("/obtener/lista-nomina-perocidad-pago")
    @Operation(summary = "Operación para obtener una lista de los bancos")
    public List<NominaPeriocidadPagoEntity> obtenerNominaPeriocidadPago()throws Exception{
        return nominaPeriocidadPagoService.obtenerNominaPeriocidadPago();
    }

    @GetMapping("/obtener/obtener-nomina-perocidad-pago/{id}")
    @Operation(summary = "Operación para obtener nomina banco")
    public ResponseEntity<?> obtenerNominaPeriocidadPago(@PathVariable Integer id) throws Exception{
        return nominaPeriocidadPagoService.obtenerNominaPeriocidadPago(id);
    }

    @PostMapping("/eliminar/eliminar-nomina-perocidad-pago/{id}")
    @Operation(summary = "Operación eliminar un tipo de nomina")
    public ResponseEntity<?> eliminarNominaPeriocidadPago(@PathVariable Integer id){
        return nominaPeriocidadPagoService.eliminarNominaPeriocidadPago(id);
    }
}
