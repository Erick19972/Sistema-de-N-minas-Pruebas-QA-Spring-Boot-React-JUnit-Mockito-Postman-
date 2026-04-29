package rh.api.sistema.configuracion.plazas;

import jakarta.persistence.Table;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rh.api.sistema.configuracion.plazas.interfaces.DatosPlazaRequest;
import rh.api.sistema.configuracion.plazas.interfaces.PlazasResponse;
import rh.api.sistema.configuracion.plazas.interfaces.TabeSpDatosPlazaProjection;
import rh.core.persistence.model.TabeSpEntity;
import rh.core.persistence.repository.TabeSpRepository;

import java.util.List;

@Slf4j
@Service
public class TabeSpService {

    @Autowired
    private TabeSpRepository tabeSpRepository;

    public List<TabeSpDatosPlazaProjection> plazasPorAprobar() throws Exception{
        try{

            return tabeSpRepository.plazasPorAprobar();

        }catch (Exception e) {
            log.error("Error inesperado en el metodo obtenerListaDatosPlazaEmpleado: {}", e.getMessage(), e);
            throw new Exception("Ocurrio un error inesperado al obtener la lista de datos de plazas y empleados");
        }
    }

    @Transactional
    public ResponseEntity<?> actualizarEstatusPlazas(RequestPlazaEstatus request){
        PlazasResponse response = new PlazasResponse();
        try{
            int resActu = tabeSpRepository.acturalizarEstatusPlaza(request);

            if(resActu > 0){
                response.setMensaje("Estatus de plaza actualizado correctamente");
                return ResponseEntity.ok(response);
            }else{
                response.setMensaje("Error al actualizar el estatus de la plaza");
                return ResponseEntity.badRequest().body(response);
            }
        }catch (Exception e){
            log.error("Error inesperado en el metodo actualizarEstatusPlza: {}", e.getMessage(), e);
            response.setMensaje("Ocurrio un error al intentar actualizar el estatus de la plaza");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    public List<String> obtenerPlazasPresupuestales() throws Exception{
        try{

            return tabeSpRepository.findDistinctPlazaPresupuestal();

        }catch (Exception e) {
            log.error("Error inesperado en el metodo obtenerListaDatosPlazaEmpleado: {}", e.getMessage(), e);
            throw new Exception("Ocurrio un error inesperado al obtener la lista de datos de plazas y empleados");
        }
    }

    public ResponseEntity<?> guardarDatosPlazaCorto(DatosPlazaRequest request) throws Exception{
        try{
            if(request == null){
                throw new Exception("El request no puede ser null");
            }

            TabeSpEntity plaza = new TabeSpEntity();

            mapDatosPlazaToPlazaEntity(plaza, request);

            TabeSpEntity resP = tabeSpRepository.save(plaza);

            DatosPlazaRequest response = new DatosPlazaRequest();

            mapPlazaEntityToDatosPlaza(response, resP);

            return ResponseEntity.ok().body(response);

        }catch (Exception e){
            log.error("Error inesperado en el metodo guardarDatosPlazaCorto: {}", e.getMessage(),e );
            throw new Exception("Ocurrio un error inesperado al intentar guardar los datos de la plaza");
        }
    }

    public void mapDatosPlazaToPlazaEntity(TabeSpEntity plaza, DatosPlazaRequest request){
        plaza.setPlazaPresupuestal(request.getPlazaPresupuestal());
        plaza.setCentroTrabajoId(request.getCentroTrabajoId());
        plaza.setCveFed(request.getCvefed());
        plaza.setPuesto(request.getPuesto());
        plaza.setCat(request.getCat());
        plaza.setSueldo(request.getSueldo());
        plaza.setHrs(request.getHrs());
        plaza.setEmpleadoId(request.getEmpleadoId());
        plaza.setEstatus(request.getEstatus());
        plaza.setDesde(request.getDesde());
        plaza.setHasta(request.getHasta());
    }

    public void mapPlazaEntityToDatosPlaza(DatosPlazaRequest plaza, TabeSpEntity request){
        plaza.setPlazaPresupuestal(request.getPlazaPresupuestal());
        plaza.setCentroTrabajoId(request.getCentroTrabajoId());
        plaza.setCvefed(request.getCveFed());
        plaza.setPuesto(request.getPuesto());
        plaza.setCat(request.getCat());
        plaza.setSueldo(request.getSueldo());
        plaza.setHrs(request.getHrs());
        plaza.setEmpleadoId(request.getEmpleadoId());
        plaza.setEstatus(request.getEstatus());
        plaza.setDesde(request.getDesde());
        plaza.setHasta(request.getHasta());
    }
    
}
