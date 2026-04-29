package rh.api.sistema.configuracion.oficinas_centrales;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;
import rh.core.persistence.model.OficinasCentralesEntity;
import rh.core.persistence.repository.OficinasCentralesRepository;

@Service
@Slf4j
public class OficinasCentralesService {
    @Autowired
    private OficinasCentralesRepository oficinasCentralesRepository;

    public List<OficinasCentralesEntity> obteneroficinasCentrales() {
        return oficinasCentralesRepository.findAll();
    };
}
