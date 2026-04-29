package rh.api.sistema.configuracion.catalogos.datos_personales;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import rh.core.persistence.model.EstadoCivilEntity;
import rh.core.persistence.model.GeneroEntity;
import rh.core.persistence.model.NivelMaximoEstudiosEntity;
import rh.core.persistence.repository.EstadoCivilRepository;
import rh.core.persistence.repository.GeneroRepository;
import rh.core.persistence.repository.NivelMaximoEstudiosRepository;

import java.util.List;

@CrossOrigin(origins = "${cors.allowed-origins}")
@RestController
@RequestMapping("/catalogos")
public class datosPersonalesController {

    @Autowired
    private EstadoCivilRepository estadoCivilRepository;

    @Autowired
    private GeneroRepository generoRepository;

    @Autowired
    private NivelMaximoEstudiosRepository nivelMaximoEstudiosRepository;

    @GetMapping("/datos_personales/estado-civil")
    public List<EstadoCivilEntity> listarEstadosCiviles() {
        return estadoCivilRepository.findAll();
    }

    @GetMapping("/datos_personales/genero")
    public List<GeneroEntity> listarGeneros() {
        return generoRepository.findAll();
    }

    @GetMapping("/datos_personales/nivel-maximo-estudios")
    public List<NivelMaximoEstudiosEntity> listarNivelesMaximosEstudios() {
        return nivelMaximoEstudiosRepository.findAll();
    }

    @GetMapping("/datos_personales/nivel-maximo-estudios/{nmeId}")
    public NivelMaximoEstudiosEntity getNivelesMaximosEstudiosById(@PathVariable String nmeId ) {
        return (NivelMaximoEstudiosEntity)nivelMaximoEstudiosRepository.findById(nmeId).orElseThrow( () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "nivel de estudios no encontrado"));
    }

    @GetMapping("/datos_personales/estado-civil/{edoCivilId}")
    public EstadoCivilEntity listarEstadosCiviles(@PathVariable Integer edoCivilId) {

        return estadoCivilRepository.findById(edoCivilId).orElseThrow( () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "estado civil no encontrado"));
    }

}