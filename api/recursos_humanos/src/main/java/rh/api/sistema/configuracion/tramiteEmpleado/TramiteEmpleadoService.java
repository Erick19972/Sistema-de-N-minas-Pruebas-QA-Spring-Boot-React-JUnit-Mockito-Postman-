package rh.api.sistema.configuracion.tramiteEmpleado;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PathVariable;
import rh.api.sistema.configuracion.constantes.TipoFolio;
import rh.api.sistema.configuracion.empleado.EmpleadoService;
import rh.api.sistema.folios.FolioService;
import rh.core.exception.ApiException;
import rh.core.persistence.model.*;
import rh.core.persistence.repository.EmpleadoRepository;
import rh.core.persistence.repository.NominaMotorCapitalHumanoRepository;
import rh.core.persistence.repository.NominaMotorPlazaRepository;
import rh.core.persistence.repository.TramiteEmpleadoRepository;

@Service
@Slf4j
public class TramiteEmpleadoService {

    @Autowired
    private TramiteEmpleadoRepository tramiteEmpleadoRepository;

    @Autowired
    private EmpleadoRepository empleadoRepository;

    @Autowired
    private NominaMotorPlazaRepository nominaMotorPlazaRepository;

    @Autowired
    private NominaMotorCapitalHumanoRepository nominaMotorCapitalHumanoRepository;

    @Autowired
    private FolioService folioService;

    public TramiteEmpleadoEntity guardarNuevoTramiteEmpleado(TramiteEmpleadoEntity tramiteEmpleado) throws Exception {
        try {

            Optional<TramiteEmpleadoEntity> findEmpleadoTramite = tramiteEmpleadoRepository.findOneByIdEmpleado(tramiteEmpleado.getIdEmpleado());
            if (findEmpleadoTramite.isPresent()) {
                throw new IllegalArgumentException("Ya se encuentra registrado un empleado con la información.");
            }
           return tramiteEmpleadoRepository.save(tramiteEmpleado); 
        } catch (Exception e) {
            throw new IllegalArgumentException("Error a crear nuevo tramite empleado.");
        }
    }

    public NominaMotorPlazaEntity getPlazaNominaPorTramite( Integer empleadoId, Integer tramiteEmpleadoId){

        Optional<TramiteEmpleadoEntity> tramiteOp = tramiteEmpleadoRepository.findByEmpleadoAndTramiteEmpleadoId(empleadoId, tramiteEmpleadoId);
        NominaMotorPlazaEntity plaza = null;

        if(tramiteOp.isPresent()){

            TramiteEmpleadoEntity tramite = tramiteOp.get();

            if( tramite.getPlazaNominaId() != null ){

                plaza =  nominaMotorPlazaRepository.findById( tramite.getPlazaNominaId() ).orElseThrow(()-> new IllegalArgumentException("No se encontró la plaza "));

            }

        }

        return plaza;

    }

    public NominaMotorCapitalHumanoEntity getPlazaCapitalHumanoPorTramite(Integer empleadoId, Integer tramiteEmpleadoId){

        Optional<TramiteEmpleadoEntity> tramiteOp = tramiteEmpleadoRepository.findByEmpleadoAndTramiteEmpleadoId(empleadoId, tramiteEmpleadoId);
        NominaMotorCapitalHumanoEntity plaza = null;

        if(tramiteOp.isPresent()){

            TramiteEmpleadoEntity tramite = tramiteOp.get();

            if( tramite.getPlazaCapitalHumanoId() != null ){

                plaza =  nominaMotorCapitalHumanoRepository.findById( Long.parseLong(tramite.getPlazaCapitalHumanoId()+"") ).orElseThrow(()-> new IllegalArgumentException("No se encontró la plaza "));

            }

        }

        return plaza;

    }

    public TramiteEmpleadoEntity actualizaEstatusTramite( CambiaEstatusTramiteRequest request ){
        TramiteEmpleadoEntity tramite = tramiteEmpleadoRepository.findById(request.getIdTramiteEmpleado())
                .orElse(null);
        if (tramite != null) {
            tramite.setEstatus(request.getEstatus());
            tramiteEmpleadoRepository.save(tramite);
        }

        tramite = tramiteEmpleadoRepository.findById(request.getIdTramiteEmpleado())
                .orElse(null);

        return tramite;
    }

    public TramiteEmpleadoEntity actualizaPlazaTramite( AsignaPlazaTramiteRequest request ){

        TramiteEmpleadoEntity tramite = tramiteEmpleadoRepository.findByEmpleadoAndTramiteEmpleadoId( request.getIdRegistroEmpleado().intValue(), request.getIdTramiteEmpleado()).orElseThrow(()->new IllegalArgumentException("Tramite no encotrada"));

        tramite.setPlazaNominaId(request.getPlazaNominasId());
        tramite.setPlazaCapitalHumanoId(request.getPlazaCapitalHumanoId());

        tramiteEmpleadoRepository.save(tramite);

        return tramite;

    }

    public List<TramiteFiltroDTO> obtenerTramitesFiltrados(
            String folio,
            Integer tipoTramite,
            String rfc,
            String nombre,
            String estatus) {

        try {
            return tramiteEmpleadoRepository.filtrarPorTodosLosCampos(folio, tipoTramite, rfc, nombre, estatus);
        } catch (Exception e) {
            log.error("Error al obtener trámites filtrados", e);
            throw new IllegalArgumentException("No se pudo obtener el listado de trámites");
        }
    }

    public ResponseEntity<TramiteEmpleadoEntity> guardarTramite( TramiteRequest request){

        try {

            EmpleadoEntity responseEmpleado = empleadoRepository.findById(request.getNumeroEmpleadoId()).orElseThrow(() ->
                    new ApiException("No se encontraron datos para el Numero de empleado" + request.getNumeroEmpleadoId())
            );
            String folio = folioService.generarFolio(TipoFolio.TRAMITE.getId());

            TramiteEmpleadoEntity newTramiteEmpleado = new TramiteEmpleadoEntity();

            newTramiteEmpleado.setEstatus("EN_PROCESO");
            newTramiteEmpleado.setFechaFin(null);
            newTramiteEmpleado.setFechaInicio(new Date());

            TipoTramiteEntity tipoTramite = new TipoTramiteEntity();
            tipoTramite.setId(request.getTipoTramiteId());
            newTramiteEmpleado.setTipoTramite(tipoTramite);
            newTramiteEmpleado.setIdEmpleado(responseEmpleado);

            // Asignar el folio generado
            newTramiteEmpleado.setFolio(folio);

            newTramiteEmpleado.setConOrden(request.getConOrden());
            newTramiteEmpleado.setConVacante(request.getConVacante());

            newTramiteEmpleado = tramiteEmpleadoRepository.save(newTramiteEmpleado);

            return ResponseEntity.ok( newTramiteEmpleado );

        }catch (Exception e){
            throw new IllegalArgumentException("Error al crear el tramite: " + e.getMessage());
        }


    }

    public TramiteEmpleadoEntity getTramiteEmpleadoById(Integer tramiteEmpleadoId){

        return tramiteEmpleadoRepository.findById(tramiteEmpleadoId).orElseThrow(()->new IllegalArgumentException(""));

    }

}
