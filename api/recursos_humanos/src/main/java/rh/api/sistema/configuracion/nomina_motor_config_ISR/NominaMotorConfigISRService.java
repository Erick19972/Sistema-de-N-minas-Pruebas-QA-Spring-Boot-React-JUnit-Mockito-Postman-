package rh.api.sistema.configuracion.nomina_motor_config_ISR;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import rh.core.persistence.model.NominaMotorConfigISREntity;

@Service
public class NominaMotorConfigISRService {

    @Autowired
    private NominaMotorConfigISRRepository repository;

    public List<NominaMotorConfigISREntity> findAll() {
        return repository.findAll();
    }

    public NominaMotorConfigISREntity save(NominaMotorConfigISREntity entity) {
        return repository.save(entity);
    }

    public Optional<NominaMotorConfigISREntity> findById(Integer id) {
        return repository.findById(id);
    }

    public void deleteById(Integer id) {
        repository.deleteById(id);
    }

    public NominaMotorConfigISREntity getById(Integer id) {
        return repository.findById(id).orElseThrow(()->new IllegalArgumentException("No se Encontro el Registro de ISR") );
    }

    public List<NominaMotorConfigISREntity> findByAnioAndTipoTabla(int anio, int tipoTabla) {
        return repository.findByAnioFiscalAndTipoTablaIsrOrderByLimiteInferior(anio, tipoTabla);
    }

}
