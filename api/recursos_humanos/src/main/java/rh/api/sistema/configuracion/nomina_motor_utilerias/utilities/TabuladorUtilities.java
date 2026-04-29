package rh.api.sistema.configuracion.nomina_motor_utilerias.utilities;

import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import rh.core.persistence.model.MotorNominaCategoriaCatEntity;
import rh.core.persistence.model.MotorNominaClaveFederalCatEntity;
import rh.core.persistence.model.MotorNominaPercepcionEntity;
import rh.core.persistence.model.MotorNominaPuestoCatEntity;
import rh.core.persistence.repository.*;

@Getter
@Setter
@Component
public class TabuladorUtilities {

    private MotorNominaClaveFederalRepository cveFedRepository;
    private MotorNominaPuestoRepository puestoRepository;
    private MotorNominaCategoryRepository categoryRepository;
    private NominaMotorPerceptionRepository perceptionRepository;
    private NominaMotorTabuladorConPlanRepository tabuladorRepository;

    public TabuladorUtilities(MotorNominaClaveFederalRepository cveFedRepository, MotorNominaPuestoRepository puestoRepository, MotorNominaCategoryRepository categoryRepository, NominaMotorPerceptionRepository perceptionRepository, NominaMotorTabuladorConPlanRepository tabuladorRepository) {
        this.cveFedRepository = cveFedRepository;
        this.puestoRepository = puestoRepository;
        this.categoryRepository = categoryRepository;
        this.perceptionRepository = perceptionRepository;
        this.tabuladorRepository = tabuladorRepository;
    }
}
