package rh.api.sistema.configuracion.nomina_motor_pension_alimenticia;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import rh.core.persistence.model.NominaMotorPensionAlimenticia;
import rh.core.persistence.repository.NominaMotorPensionAlimenticiaRepository;

import java.util.List;
import java.util.Optional;

@Service
public class PensionAlimenticiaService {

    private final NominaMotorPensionAlimenticiaRepository repository;

    @Autowired
    public PensionAlimenticiaService(NominaMotorPensionAlimenticiaRepository repository) {
        this.repository = repository;
    }

    // CREATE
    public NominaMotorPensionAlimenticia guardar(NominaMotorPensionAlimenticia pension) {
        return repository.save(pension);
    }

    // READ - Obtener todos
    public List<NominaMotorPensionAlimenticia> obtenerTodos() {
        return repository.findAll();
    }

    // READ - Obtener por ID
    public Optional<NominaMotorPensionAlimenticia> obtenerPorId(Integer id) {
        return repository.findById(id);
    }

    // UPDATE
    public NominaMotorPensionAlimenticia actualizar(Integer id, NominaMotorPensionAlimenticia nuevaPension) {
        return repository.findById(id)
                .map(p -> {
                    p.setEmpleadoId(nuevaPension.getEmpleadoId());
                    p.setIdBanco(nuevaPension.getIdBanco());
                    p.setIdPersonaAcreedor(nuevaPension.getIdPersonaAcreedor());
                    p.setCuentaClabe(nuevaPension.getCuentaClabe());
                    p.setIdRegla(nuevaPension.getIdRegla());
                    p.setNumeroQuincenaInicio(nuevaPension.getNumeroQuincenaInicio());
                    p.setNumeroQuincenaFin(nuevaPension.getNumeroQuincenaFin());
                    return repository.save(p);
                })
                .orElseThrow(() -> new RuntimeException("Pensión no encontrada con ID: " + id));
    }

    // DELETE
    public void eliminar(Integer id) {
        repository.deleteById(id);
    }

    // READ - Obtener pensiones por ID de empleado
    public List<NominaMotorPensionAlimenticia> obtenerPorEmpleadoId(Integer empleadoId) {
        return repository.findByEmpleadoId(empleadoId);
    }

}
