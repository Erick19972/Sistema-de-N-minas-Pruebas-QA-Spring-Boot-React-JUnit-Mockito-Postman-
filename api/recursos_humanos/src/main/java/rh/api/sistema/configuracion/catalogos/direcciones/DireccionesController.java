package rh.api.sistema.configuracion.catalogos.direcciones;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import rh.core.persistence.model.TipoCatalogoColoniasEntity;
import rh.core.persistence.model.TipoCatalogoEstadosEntity;
import rh.core.persistence.model.TipoCatalogoMunicipiosEntity;
import rh.core.persistence.repository.TipoCatalogoColoniasRepository;
import rh.core.persistence.repository.TipoCatalogoEstadosRepository;
import rh.core.persistence.repository.TipoCatalogoMunicipiosRepository;

@CrossOrigin(origins = "${cors.allowed-origins}") 
@RestController
@RequestMapping("/catalogos")
@Tag(name = "catalogos")
@Slf4j
public class DireccionesController {


    @Autowired
    private TipoCatalogoEstadosRepository tipoCatalogoEstadosRepository;

    @Autowired
    private TipoCatalogoMunicipiosRepository tipoCatalogoMunicipiosRepository;

    @Autowired 
    private TipoCatalogoColoniasRepository tipoCatalogoColoniasRepository;


    @GetMapping("/estados")
    public ResponseEntity<List<TipoCatalogoEstadosEntity>> getEstados(){
        List<TipoCatalogoEstadosEntity> lstStates = tipoCatalogoEstadosRepository.getAllEstados().orElseThrow( () -> new IllegalArgumentException("Sin Resultados"));;
        return  ResponseEntity.ok().body(lstStates);
    }

    @GetMapping("/estados/{estadoId}")
    public ResponseEntity<TipoCatalogoEstadosEntity> getStateById(@PathVariable Integer estadoId){
        TipoCatalogoEstadosEntity estado = tipoCatalogoEstadosRepository.getEstadoById(estadoId).orElseThrow( () -> new IllegalArgumentException("Sin Resultados"));;
        return  ResponseEntity.ok().body(estado);
    }

    
    @GetMapping("/estados/{estadoId}/municipios")
    public ResponseEntity<List<TipoCatalogoMunicipiosEntity>> getMunicipiosByEstadoId(@PathVariable Integer estadoId){
        List<TipoCatalogoMunicipiosEntity> municipios = (List<TipoCatalogoMunicipiosEntity>) tipoCatalogoMunicipiosRepository.getMunicipiosByEstadoId(estadoId).orElseThrow( () -> new IllegalArgumentException("Sin Resultados"));;
        return  ResponseEntity.ok().body(municipios);
    }

    @GetMapping("/estados/{estadoId}/municipios/{municipioId}")
    public ResponseEntity<TipoCatalogoMunicipiosEntity> getMunicipiosByEstadoId(@PathVariable Integer estadoId, @PathVariable Integer municipioId){
        TipoCatalogoMunicipiosEntity lstTown = tipoCatalogoMunicipiosRepository.getMunicipiosById(estadoId,municipioId).orElseThrow( () -> new IllegalArgumentException("Sin Resultados"));;
        return  ResponseEntity.ok().body(lstTown);
    }

    @GetMapping("/estados/{estadoId}/municipios/{municipioId}/colonias")
    public ResponseEntity<List<DTOColonias>> getColonasByEstadoId(@PathVariable Integer estadoId, @PathVariable Integer municipioId){
        List<DTOColonias> listaColonias = tipoCatalogoColoniasRepository.getColoniasByEstadoId(estadoId, municipioId);
        if (listaColonias == null || listaColonias.isEmpty()) {
            return ResponseEntity.noContent().build(); 
        }
        return ResponseEntity.ok(listaColonias);
    }

    @GetMapping("/municipios/{municipioId}/colonias/{coloniaId}")
    public ResponseEntity<TipoCatalogoColoniasEntity> getColoniasById(@PathVariable Integer municipioId, @PathVariable Integer coloniaId){
        TipoCatalogoColoniasEntity colonias = tipoCatalogoColoniasRepository.getColoniasById(municipioId, coloniaId).orElseThrow( () -> new IllegalArgumentException("Sin Resultados"));
        return  ResponseEntity.ok().body(colonias);
    }

   // @GetMapping("/colonias/codigoPostal/{codigoPostal}")
    //public ResponseEntity<List<TipoCatalogoColoniasEntity>> getColoniasByCodigoPostal(@PathVariable String codigoPostal){
       //  List<TipoCatalogoColoniasEntity> lstNeigh = tipoCatalogoColoniasRepository.getColoniasByCodigoPostal(codigoPostal).orElseThrow( () -> new IllegalArgumentException("Sin Resultados"));
      //   return  ResponseEntity.ok().body(lstNeigh);

   //  }

   
// Define una ruta HTTP GET que responde a peticiones como /colonias/codigoPostal/12345
@GetMapping("/colonias/codigoPostal/{codigoPostal}")
// Método del controlador que maneja la petición y devuelve una respuesta HTTP con una lista de ColoniaResponse
public ResponseEntity<List<ColoniaResponse>> getColoniasByCodigoPostalResponse(@PathVariable String codigoPostal) {
    
    // Llama al repositorio para obtener las colonias que coincidan con el código postal proporcionado
    List<ColoniaResponse> response = tipoCatalogoColoniasRepository.getColoniasResponseByCodigoPostal(codigoPostal);

    // Verifica si la lista está vacía o es null, en cuyo caso retorna un código HTTP 204 (No Content)
    if (response == null || response.isEmpty()) {
        return ResponseEntity.noContent().build();
    }

    // Si se encuentran resultados, los retorna con un código HTTP 200 (OK) y el cuerpo contiene la lista de colonias
    return ResponseEntity.ok(response);
}


}
