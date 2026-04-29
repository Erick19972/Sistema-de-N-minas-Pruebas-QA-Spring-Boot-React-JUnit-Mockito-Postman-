package rh.api.sistema.configuracion.nomina_motor_tabulador;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.CrossOrigin;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import rh.core.persistence.model.CatPuestoTipoPlaza;
import rh.core.persistence.model.NominaMotorTabuladorBaseConPlan;



@CrossOrigin(origins = "${cors.allowed-origins}") 
@RestController
@RequestMapping("/nomina-motor-tabulador")
@Tag(name = "Nomina tabulador Percepciones")
@Slf4j
public class TabuladoresController {
    
    @Autowired
    TabuladorConPlanService tabuladorConPlanService;

    @PostMapping("/tabulador")
    public ResponseEntity<List<NominaMotorTabuladorBaseConPlan>> saveTabuladorConPlan(){
        List<NominaMotorTabuladorBaseConPlan> lstTabuladorCP = tabuladorConPlanService.tabuladorDataProces();
        return new ResponseEntity<>( lstTabuladorCP, HttpStatus.CREATED);
    }


    @PostMapping("/getTiposPlaza")
    public ResponseEntity<List<CatPuestoTipoPlaza>>getTiposPlaza(){
        // revisar antes de enviar el proceso
        List<CatPuestoTipoPlaza> lstTabuladorCP = tabuladorConPlanService.processXSL();
        return new ResponseEntity<>( lstTabuladorCP, HttpStatus.CREATED);
    }

    @PostMapping("/updateTipoModelo")
    public ResponseEntity<List<CatPuestoTipoPlaza>>updateTipoModelo(){
        List<CatPuestoTipoPlaza> lstTabuladorCP = tabuladorConPlanService.processXSL();
        return new ResponseEntity<>( lstTabuladorCP, HttpStatus.CREATED);
    }
}
