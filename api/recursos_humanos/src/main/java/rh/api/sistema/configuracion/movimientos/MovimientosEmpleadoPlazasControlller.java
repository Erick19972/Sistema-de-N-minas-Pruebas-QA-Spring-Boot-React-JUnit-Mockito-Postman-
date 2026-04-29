package rh.api.sistema.configuracion.movimientos;


import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rh.api.sistema.configuracion.nomina_motor_tabuladores.dto.CargaTabuladorResponse;
import rh.core.persistence.model.EmpleadoEntity;
import rh.core.persistence.model.MotivosMovimientoEntity;

@CrossOrigin(origins = "${cors.allowed-origins}")
@RestController
@RequestMapping("/api/movimientos")
@RequiredArgsConstructor
@Slf4j
public class MovimientosEmpleadoPlazasControlller {

    @Autowired
    AplicaMovimientosService service;

    @PostMapping(value = "/plazas")
    @Operation(summary = "Genera los movimientos .")
    public ResponseEntity<EmpleadoEntity> generaMovimientosPlaza(@RequestBody AplicaMovimientosRequest request){
        return ResponseEntity.ok( service.ejecutaMovimientos(request) ) ;
    }


}
