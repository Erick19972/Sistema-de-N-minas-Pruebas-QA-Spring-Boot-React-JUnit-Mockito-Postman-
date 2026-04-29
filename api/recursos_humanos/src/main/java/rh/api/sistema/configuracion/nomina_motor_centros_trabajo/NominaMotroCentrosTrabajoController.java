package rh.api.sistema.configuracion.nomina_motor_centros_trabajo;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import rh.core.persistence.model.MotorNominaCentroTrabajoEntity;

@CrossOrigin(origins = "${cors.allowed-origins}") 
@RestController
@RequestMapping("/nomina-motor-centros-trabajo")
public class NominaMotroCentrosTrabajoController {

    @Autowired
    private NominaMotorCentrosTrabajoService nomCentrosTrabajoService;

    @GetMapping("/")
    @Operation(summary = "Operaci\u00f3n para obtener todos los centros de trabajo")
    public ResponseEntity<List<MotorNominaCentroTrabajoEntity>> obtenerEmpleadoPorId( ) throws  Exception{
        List<MotorNominaCentroTrabajoEntity> centros = nomCentrosTrabajoService.getCentrosTrabajo();

        if (centros.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(centros);
    }


    @GetMapping("/obtenerCCT/{cct}")
    @Operation(summary = "Operación para los datos del centro de trabajo")
    public ResponseEntity<?> obtenerCentroTrabajo(@PathVariable final String cct) {
        return nomCentrosTrabajoService.getCentroTrabajoByClave(cct);
    }



}
