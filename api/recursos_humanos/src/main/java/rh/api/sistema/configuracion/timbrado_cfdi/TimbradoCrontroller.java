package rh.api.sistema.configuracion.timbrado_cfdi;

import rh.api.sistema.configuracion.nomina_motor_calculo.dto.FiltrosBusquedaRequest; 
 

import org.springframework.beans.factory.annotation.Autowired; 
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;

@CrossOrigin(origins = "${cors.allowed-origins}") 
@RestController
@RequestMapping("/timbrado-cfdi")
@Tag(name = "Nomina timbrado")
@Slf4j
public class TimbradoCrontroller {
    
    @Autowired
    private TimbradoService timbradoService;



    @GetMapping("/pruebaTimbradoCfdi")
    @Operation(summary = "Operaci\u00f3n para envio de un CFDI a pruebas")
    public ResponseEntity<?> testTimbreCfdi(){

        timbradoService.pruebaTimbradoLocal();  
               
        return ResponseEntity.ok().body("Proceso timbrado ejecutado.");
    }

    @PostMapping("/empleadoTimbradoCfdi")
    public ResponseEntity<?> buscarPorFiltros(@RequestBody FiltrosBusquedaRequest request,
            @PageableDefault(size = 20, page = 0) Pageable pageable) {

            String respuesta =  timbradoService.generaCFDI(request, pageable);
        
        //if (resultado.isEmpty()) {
        //    return ResponseEntity.noContent().build();
        //}
        return ResponseEntity.ok(respuesta);
    }
}
