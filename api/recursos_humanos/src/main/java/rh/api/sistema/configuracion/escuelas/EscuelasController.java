package rh.api.sistema.configuracion.escuelas;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import rh.core.persistence.model.EscuelasEntity;
import rh.core.persistence.model.TipoEscuelaEntity;

@CrossOrigin(origins = "${cors.allowed-origins}") 
@RestController
@RequestMapping("/escuelas")
@Tag(name = "Escuelas")
@Slf4j
public class EscuelasController {

    @Autowired
    private EscuelasService escuelasService;

    @GetMapping("/obtenerEscuelaPorId/{id}")
    @Operation(summary = "Operaci\u00f3n para obtener una escuela por ID")
    public ResponseEntity<?> obtenerEscuelaPorId(
           // @Parameter(name = "Authorization", in = ParameterIn.HEADER, required = true, example = "Bearer ",
             //       description = "Bearer <JWT Token>", schema = @Schema(type = "string"))
            //@RequestHeader final String authorization,
            @PathVariable final Integer id) throws Exception {
        //ResponseEntity <?> isValid = authService.verifyJwt(authorization);
        //if (isValid.equals(ResponseEntity.ok())) {
            return escuelasService.obtenerEscuelaPorId(id);
        //} else {
          //  return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("JWT inválido");
        //}
    }

    @GetMapping("/obtenerEscuelas")
    @Operation(summary = "Operaci\u00f3n para obtener una lista de escuelas")
    public List<EscuelasEntity> obtenerEscuelas() throws Exception {
        return escuelasService.obtenerEscuelas();
    }

    @PostMapping("/guardarEscuela")
    @Operation(summary = "Operaci\u00f3n para guardar o modificar escuelas")
    public EscuelasEntity guardarEscuela(@RequestBody EscuelasEntity request) throws Exception {
        return escuelasService.guardarEscuela(request);
    }

    @PostMapping("/eliminarEscuelaPorId/{id}")
    @Operation(summary = "Operaci\u00f3n para eliminar una escuela por ID")
    public boolean eliminarEscuelaPorId(@PathVariable final Integer id) {
        return escuelasService.eliminarEscuelaPorId(id);
    }

    @GetMapping("/obtenerEscuelaPorSupervisionId/{id}")
    @Operation(summary = "Operaci\u00f3n para obtener una escuela por ID")
    public ResponseEntity<?> obtenerEscuelaPorSupervisionId(
            @PathVariable final Integer id) throws Exception {
            return escuelasService.obtenerEscuelaPorSupervisionId(id);
    }
    
    @GetMapping("/obtenerTiposDeEscuelas")
    @Operation(summary = "Operaci\u00f3n para obtener una lista de escuelas")
    public List<TipoEscuelaEntity> obtenerTiposDeEscuelas() throws Exception {
        return escuelasService.obtenerTiposDeEscuelas();
    }

}
