package rh.api.sistema.configuracion.nomina_tipos_otro_pago;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import rh.core.persistence.model.NominaTiposOtroPagoEntity;

@RestController
@RequestMapping("/nomina-tipos-otro-pago")
@Tag(name = "Nomina Tipos Otro Pago")
@Slf4j
public class NominaTiposOtroPagoController {

    @Autowired
    private NominaTiposOtroPagoService nominaTiposOtroPagoService;

    @GetMapping("/obtenerTiposOtroPagoPorId/{id}")
    @Operation(summary = "Operaci\u00f3n para obtener un tipo otro Pago por ID")
    public ResponseEntity<?> obtenerTiposOtroPagoPorId(@PathVariable("id")  final Integer id) throws Exception {
        return nominaTiposOtroPagoService.obtenerTiposOtroPagoPorId(id);
    }

    @CrossOrigin(origins = "https://localhost:3000")
    @GetMapping("/obtenerTiposOtroPago")
    @Operation(summary = "Operaci\u00f3n para obtener una lista de tipo de otro Pago ")
    public List<NominaTiposOtroPagoEntity> obtenerTiposOtroPago() throws Exception {
        return nominaTiposOtroPagoService.obtenerTiposOtroPago();
    }

    @CrossOrigin(origins = "https://localhost:3000")
    @PostMapping("/guardarTiposOtroPago")
    @Operation(summary = "Operaci\u00f3n para guardar o modificar un tipo otro Pago")
    public NominaTiposOtroPagoEntity guardarTiposOtroPago(@RequestBody NominaTiposOtroPagoEntity request) throws Exception {
        return nominaTiposOtroPagoService.guardarTiposOtroPago(request);
    }

    @CrossOrigin(origins = "https://localhost:3000")
    @PostMapping("/eliminarTiposOtroPagoPorId/{id}")
    @Operation(summary = "Operaci\u00f3n para eliminar un tipo otro Pago por ID")
    public boolean eliminarTiposOtroPagoPorId(@PathVariable("id")  final Integer id) {
        return nominaTiposOtroPagoService.eliminarTiposOtroPagoPorId(id);
    }
}
