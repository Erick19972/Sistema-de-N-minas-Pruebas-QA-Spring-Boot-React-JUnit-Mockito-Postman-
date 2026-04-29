package rh.api.sistema.configuracion.nomina_motor_calculo.nomina_motor_concepto_regla;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import rh.core.persistence.model.NominaMotorConceptoRegla;


import java.util.List;
import java.util.Optional;

@Service
public class NominaMotorConceptoReglaService {

    @Autowired
    private NominaMotorConceptoReglaRepositoryExt repository;

    // Crear o actualizar
    public NominaMotorConceptoRegla save(NominaMotorConceptoRegla regla) {
        return repository.save(regla);
    }

    // Obtener todos
    public List<NominaMotorConceptoRegla> findAll() {
        return repository.findAll();
    }

    // Obtener por ID
    public Optional<NominaMotorConceptoRegla> findById(Integer id) {
        return repository.findById(id);
    }

    // Eliminar por ID
    public void deleteById(Integer id) {
        repository.deleteById(id);
    }

    // Actualizar (opcional si quieres separar la lógica)
    public NominaMotorConceptoRegla update(Integer id, NominaMotorConceptoRegla nuevaRegla) {
        return repository.findById(id).map(reglaExistente -> {
            reglaExistente.setCodigoConcepto(nuevaRegla.getCodigoConcepto());
            reglaExistente.setContenidoRegla(nuevaRegla.getContenidoRegla());
            reglaExistente.setDescripcion(nuevaRegla.getDescripcion());
            reglaExistente.setTipoRegla(nuevaRegla.getTipoRegla());
            return repository.save(reglaExistente);
        }).orElseThrow(() -> new RuntimeException("Regla no encontrada con ID: " + id));
    }
}
