package rh.api.sistema.configuracion.plazas;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import rh.api.sistema.configuracion.plazas.interfaces.DatosPlazaRequest;
import rh.api.sistema.configuracion.plazas.interfaces.PlazasResponse;
import rh.api.sistema.configuracion.plazas.interfaces.TabeSpDatosPlazaProjection;

@CrossOrigin(origins = "${cors.allowed-origins}") 
@RestController
@RequestMapping("/api/tabe-sp/plazas")
@Tag(name = "Plazas")
public class TabeController {

    @Autowired
    private TabeSpService tabeSpService;

    @GetMapping("/obtener-lista/datos/plazas-por-aprobar")
    @Operation(summary = "Operaci\u00f3n para obtener la lista de datos de plazas y empleados")
    public List<TabeSpDatosPlazaProjection> plazasPorAprobar()throws Exception{
        return tabeSpService.plazasPorAprobar();
    }
  
    @PostMapping("/actualizar/estatus-plaza")
    @Operation(summary = "Operaci\u00f3n para cambiar el estatus de la plaza")
    public ResponseEntity<?> actualizarEstatusPlazas(@RequestBody RequestPlazaEstatus request){
        return tabeSpService.actualizarEstatusPlazas(request);
    }
   
    @GetMapping("/obtener-lista/obtener-plazas-presupuestales")
    @Operation(summary = "Operaci\u00f3n para obtener la lista de datos de plazas y empleados")
    public List<String> obtenerPlazasPresupuestales()throws Exception{
        return tabeSpService.obtenerPlazasPresupuestales();
    }
   
    @PostMapping("/guardar-datos/plazas-corto")
    @Operation(summary = "Operaci\u00f3n para guardar algunos datos de las plazas")
    public ResponseEntity<?> guardarDatosPlazaCorto(@RequestBody DatosPlazaRequest request) throws Exception{
        return tabeSpService.guardarDatosPlazaCorto(request);
    }

}
