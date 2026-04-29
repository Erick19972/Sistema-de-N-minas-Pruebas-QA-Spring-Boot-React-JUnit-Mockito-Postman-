package rh.api.sistema.configuracion.nomina_motor_cat_puestos;



import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import rh.api.sistema.configuracion.empleado.interfaces.EmpleadoPlazaHistoricoResponse;
import rh.api.sistema.configuracion.nomina_motor_cat_puestos.dtos.DatosCatPuestosDTO;
import rh.api.sistema.configuracion.nomina_motor_cat_puestos.dtos.DatosCategoriaDTO;
import rh.api.sistema.configuracion.nomina_motor_tabuladores.NominaMotorTabuladoresService;
import rh.core.persistence.model.MotorNominaCategoriaCatEntity;
import rh.core.persistence.model.NominaMotorCatPuestoEntity;
import rh.core.persistence.repository.NominaMotorTabuladoresRepository;

@CrossOrigin(origins = "${cors.allowed-origins}") 
@RestController
@RequestMapping("/nomina-motor-cat-puestos")
@Tag(name = "Catalogo de Puestos")
@Slf4j
public class NominaMotorCatPuestosController {

    @Autowired
    private NominaMotorCatPuestosService nomMotCatPuestosService;

    @GetMapping("")
    public ResponseEntity<?> getPuestos(@RequestParam Optional<String> cvefed,
                                        @RequestParam Optional<String> puesto,
                                        @RequestParam Optional<String> categoria)
    {

        String paramValue = cvefed.orElse("");
        if(paramValue != null && !paramValue.isEmpty()){
            return ResponseEntity.ok().body( nomMotCatPuestosService.getPuestoByCveFed(paramValue) );
        } else {
            return nomMotCatPuestosService.getPuestosAll();
        }
        
    }

    @GetMapping("/tabuladores/interino/sueldo")
    public ResponseEntity<?> getSueldoAndData(  @RequestParam(required = false) String cvefed,
                                                @RequestParam(required = false) String puesto,
                                                @RequestParam(required = false) String categoria)
    {


            return ResponseEntity.ok().body( nomMotCatPuestosService.getCategoriasByCveFedAndPuestoAndCat(cvefed, puesto, categoria) );

    }

    @GetMapping("/{id}")
    public NominaMotorCatPuestoEntity getPuesto(@PathVariable("id")  final Long id) {
        return nomMotCatPuestosService.getCatPuestoById(id);
    }

    @GetMapping("/clave-federal")
    public ResponseEntity<?> getPuestos() {
        return nomMotCatPuestosService.getClaveFederalAll();
    }

    @GetMapping("/clave-federal/{cvefederal}/puestos")
    public ResponseEntity<?> getPuestosByCveFed(@PathVariable("cvefederal")  final String cvefederal){
        List<DatosCatPuestosDTO> puestos = nomMotCatPuestosService.getPuestoByCveFed(cvefederal);
        return  ResponseEntity.ok().body(puestos);
    }

    @GetMapping("/clave-federal/{cvefederal}/puestos/{idpuesto}/categorias")
    public ResponseEntity<?> getPuestosByCveFed(@PathVariable("cvefederal")  final String cvefederal,@PathVariable("idpuesto")  final Integer idpuesto){
        List<DatosCategoriaDTO> categorias = nomMotCatPuestosService.getCategoriasByCveFedAndPuestoId(cvefederal, idpuesto);
        return  ResponseEntity.ok().body(categorias);
    }


}
