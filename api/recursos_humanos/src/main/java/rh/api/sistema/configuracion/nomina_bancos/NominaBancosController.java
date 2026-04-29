package rh.api.sistema.configuracion.nomina_bancos;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rh.core.persistence.model.NominaBancosEntity;

import java.util.List;


@CrossOrigin(origins = "${cors.allowed-origins}") 
@RestController
@RequestMapping("/nomina-bancos")
@Tag(name = "Nomina Bancos")
@Slf4j
public class NominaBancosController {

    @Autowired
    private NominaBancosService nominaService;

    @PostMapping("/guardar-nomina-bancos")
    @Operation(summary = "Operaci\u00f3n para guardar o actualizar un banco")
    public NominaBancosEntity guardarNominaBancos(@RequestBody NominaBancosEntity request) throws Exception{
        return nominaService.guardarNominaBancos(request);
    }

    @PostMapping("/actualizar-nomina-banco")
    @Operation(summary = "Operación para actualizar banco")
    public NominaBancosEntity actualizarNominaBancos(@RequestBody NominaBancosEntity request)throws Exception{
        return nominaService.actualizarNominaBanco(request);
    }

    @GetMapping("/obtener/lista-nomina-bancos")
    @Operation(summary = "Operación para obtener una lista de los bancos")
    public List<NominaBancosEntity> obtenerNominaBancos()throws Exception{
        return nominaService.obtenerNominaBancos();
    }

    @GetMapping("/obtener/obtener-nomina-banco/{id}")
    @Operation(summary = "Operación para obtener nomina banco")
    public ResponseEntity<?> obtenerNominaBanco(@PathVariable Integer id) throws Exception{
        return nominaService.obtenerNominaBanco(id);
    }

    @PostMapping("/eliminar/eliminar-nomina-nomina/{id}")
    @Operation(summary = "Operación eliminar un tipo de nomina")
    public ResponseEntity<?> eliminarNominaBanco(@PathVariable Integer id){
        return nominaService.eliminarNominaBanco(id);
    }
}
