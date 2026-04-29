package rh.api.sistema.configuracion.nomina_motor_centros_trabajo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;
import rh.core.persistence.model.MotorNominaCentroTrabajoEntity;
import rh.core.persistence.repository.MotorNominaCentroTrabajoRepository;

import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class NominaMotorCentrosTrabajoService {

    @Autowired
    private MotorNominaCentroTrabajoRepository motorNominaCentroTrabajoRepository;

    public List<MotorNominaCentroTrabajoEntity> getCentrosTrabajo(){
       return motorNominaCentroTrabajoRepository.findAll();
    }
    
    
    public ResponseEntity<?> getCentroTrabajoByClave(String clave){
        Optional<MotorNominaCentroTrabajoEntity> centro = motorNominaCentroTrabajoRepository.findByClaveCct(clave);
        if(centro.isPresent()){
            return ResponseEntity.ok(centro.get());
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Centro de trabajo no localizado.");
        }        
    }

}
