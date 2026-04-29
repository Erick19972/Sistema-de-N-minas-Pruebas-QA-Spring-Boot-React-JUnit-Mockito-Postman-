package rh.api.sistema.configuracion.oficinas_centrales;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;

import rh.core.persistence.model.OficinasCentralesEntity;

@CrossOrigin(origins = "${cors.allowed-origins}") 
@RestController
@RequestMapping("/oficinasCentrales")
public class OficinasCentralesController {
    
    @Autowired
    private OficinasCentralesService oficinasCentralesService;

    @GetMapping("/obteneroficinasCentrales")
    public List<OficinasCentralesEntity> obteneroficinasCentrales() {
        return oficinasCentralesService.obteneroficinasCentrales();
    }
}
