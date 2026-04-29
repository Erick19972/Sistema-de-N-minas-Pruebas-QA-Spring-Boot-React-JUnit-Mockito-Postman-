package rh.api.sistema.configuracion.capital_humano;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import rh.api.sistema.configuracion.capital_humano.dtos.DatosCapitalHumanoPlazaDTO;
import rh.api.sistema.configuracion.capital_humano.dtos.DatosCapitalHumanoPlazaProyection;
import rh.api.sistema.configuracion.capital_humano.interfaces.CapitalHumanoEmpleadoResponse;
import rh.api.sistema.configuracion.capital_humano.interfaces.EmpleadoCapitalHumanoPlazaData;
import rh.api.sistema.configuracion.capital_humano.interfaces.HistorialCapitalHumanoPlazaResponse;
import rh.api.sistema.configuracion.empleado.dto.EmpleadoPlazaProjection;
import rh.api.sistema.configuracion.fup.MovimientoLaboralIdResponse;
import rh.api.sistema.configuracion.fup.interfaces.EmpleadoFupDTO;
import rh.api.sistema.configuracion.fup.interfaces.FupData;
import rh.api.sistema.configuracion.fup.interfaces.FupResponse;
import rh.api.sistema.configuracion.nomina_motor_cat_puestos.dtos.DatosCatPuestosDTO;
import rh.api.sistema.configuracion.nomina_motor_cat_puestos.dtos.DatosPuestosResponse;
import rh.api.sistema.configuracion.nomina_motor_utilerias.dtos.DatosPlazaCompletaDTO;
import rh.api.sistema.configuracion.nomina_motor_utilerias.dtos.DatosPlazaCompletaProyection;
import rh.api.sistema.configuracion.plazas.interfaces.PlazaEmpleadoResponse;
import rh.api.sistema.configuracion.plazas.DividirPlazaManualRequest;
import rh.api.sistema.configuracion.plazas.PlazaAsignadaDTO;
import rh.api.sistema.configuracion.plazas.PlazaDividida;
import rh.api.sistema.configuracion.plazas.interfaces.EmpleadoPlazaData;
import rh.api.sistema.configuracion.plazas.interfaces.HistorialPlazaResponse;
import rh.api.sistema.configuracion.plazas.interfaces.PlazaDTO;
import rh.api.sistema.configuracion.plazas.interfaces.PlazaProjection;
import rh.api.sistema.configuracion.plazas.interfaces.PlazasResponse;
import rh.api.sistema.folios.FolioService;
import rh.core.persistence.model.*;
import rh.core.persistence.repository.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class CapitalHumanoPlazasService {

    @Autowired
    private NominaMotorCapitalHumanoRepository capitalHumanoPlazaRepository;

    @Autowired
    private EmpleadoRepository empleadoRepository;

    @Autowired
    private NominaMotorEmpleadoCapitalHumanoPlazasRepository motorEmpleadoCapitalHumanoPlazaRepo;

     @Autowired
    private  MotorNominaClaveFederalRepository motorNCatCveFedRepository;


    @Autowired
    private EstatusPlazaRepository repository;

    @Autowired
    private FolioService folioService;

    public NominaMotorCapitalHumanoEntity getPlazaById(Long id)  throws Exception{



        Optional<NominaMotorCapitalHumanoEntity> plazaTmp = capitalHumanoPlazaRepository.findById(id);
        if (!plazaTmp.isPresent()) {
            throw new IllegalArgumentException("No se encontró el Capital Humano Plaza: " + id);
        }

       /*DatosCatPuestosDTO puestoDto =  motorNCatPuestoRepository.getCatPuestoById(plazaTmp.get().getPuesto().getId());
       Gson gson = new Gson();
       JsonObject jsonObject = gson.fromJson(gson.toJson(plazaTmp.get()), JsonObject.class);

       if(puestoDto != null){

        DatosPuestosResponse puest = new DatosPuestosResponse();
        puest.setCatPuestoId(puestoDto.getCatPuestoId());
        puest.setCategoriaId(puestoDto.getCategoriaId());
        puest.setClaveFederalId(puestoDto.getClaveFederalId());
        puest.setPuestoId(puestoDto.getPuestoId());
        puest.setCategoriaName(puestoDto.getCategoriaName());
        puest.setCvefed(puestoDto.getCvefed());
        puest.setPuestoName(puestoDto.getPuestoName());

        puest.setModeloId(puestoDto.getModeloId());
        puest.setModelo(puestoDto.getModelo());
        puest.setSubModelo(puestoDto.getSubModelo());

        JsonObject jsonObjectPuest = gson.fromJson(gson.toJson(puest), JsonObject.class);
            jsonObject.remove("puesto");
            jsonObject.add("puesto", jsonObjectPuest);
           
    } */

        return plazaTmp.get();
       //return jsonObject.toString();

    }

    public List<PlazaDTO> listaEmpleados(Long idPlaza) {

        List<PlazaProjection> projections = null ; // nominaMotorPlazaRepository.listarDatosPlazaById(idPlaza);
        return projections.stream().map(projection -> {
            PlazaDTO dto = new PlazaDTO();
            dto.setCategoria(projection.getCategoria());
            dto.setPuesto(projection.getPuesto());
            dto.setClaveFederal(projection.getClaveFederal());
            dto.setClaveCct(projection.getClaveCct());
            dto.setNombreCct(projection.getNombreCct());
            dto.setPlazaPresupuestal(projection.getPlazaPresupuestal());
            dto.setCodigoPago(projection.getCodigoPago());
            dto.setHrs(projection.getHrs());
            dto.setUnidad(projection.getUnidad());
            dto.setSubUnidad(projection.getSubUnidad());
            // dto.setDesde(projection.getDesde());
            // dto.setHasta(projection.getHasta());
            return dto;
        }).collect(Collectors.toList());
    }

    public CapitalHumanoEmpleadoResponse getEmpleadoPlaza(Long idPlaza) {

        Optional<DatosCapitalHumanoPlazaProyection> plaza = capitalHumanoPlazaRepository.datosCapitalHumanoPlazaById(idPlaza);

        DatosCapitalHumanoPlazaDTO dto = new DatosCapitalHumanoPlazaDTO();
        if (plaza.isPresent()) {

            dto.setPlaza_id(plaza.get().getPlaza_id());
            dto.setClavePresupuestal(plaza.get().getClavePresupuestal());
            dto.setCod(plaza.get().getCod());
            dto.setCons(plaza.get().getCons());
            dto.setCve_fed_id(plaza.get().getCve_Fed_Id());
            dto.setCvefed(plaza.get().getCvefed());
            dto.setHoras(plaza.get().getHoras());
            dto.setMotivo(plaza.get().getMotivo());
            dto.setUnidad(plaza.get().getUnidad());
            dto.setSubUnidad(plaza.get().getSubUnidad());
            dto.setNumero(plaza.get().getNumero());
            dto.setNivel_sueldo(plaza.get().getNivel_Sueldo());
        }

        List<EmpleadoPlazaProjection> empleados = empleadoRepository.getEmpleadoCapHumanPlazaByIdPlaza(idPlaza);

        CapitalHumanoEmpleadoResponse response = new CapitalHumanoEmpleadoResponse();
        response.setEmpleadoActual(empleados);
        response.setPlaza(dto);

        return response;
    }

    public HistorialCapitalHumanoPlazaResponse getHistorialEmpleadosPlaza(Long idPlaza) {

         Optional<DatosCapitalHumanoPlazaProyection> plaza = capitalHumanoPlazaRepository.datosCapitalHumanoPlazaById(idPlaza);

        DatosCapitalHumanoPlazaDTO dto = new DatosCapitalHumanoPlazaDTO();
        if (plaza.isPresent()) {

            dto.setPlaza_id(plaza.get().getPlaza_id());
            dto.setClavePresupuestal(plaza.get().getClavePresupuestal());
            dto.setCod(plaza.get().getCod());
            dto.setCons(plaza.get().getCons());
            dto.setCve_fed_id(plaza.get().getCve_Fed_Id());
            dto.setCvefed(plaza.get().getCvefed());
            dto.setHoras(plaza.get().getHoras());
            dto.setMotivo(plaza.get().getMotivo());
            dto.setUnidad(plaza.get().getUnidad());
            dto.setSubUnidad(plaza.get().getSubUnidad());
            dto.setNumero(plaza.get().getNumero());
            dto.setNivel_sueldo(plaza.get().getNivel_Sueldo());
        }

        List<EmpleadoPlazaProjection> empleados = empleadoRepository.getEmpleadoCapHumanPlazaByIdPlaza(idPlaza);

        List<EmpleadoPlazaProjection> hitorico = empleadoRepository.getEmpleadosHistoricoCapHumanoByIdPlaza(idPlaza);

        HistorialCapitalHumanoPlazaResponse response = new HistorialCapitalHumanoPlazaResponse();
        response.setEmpleadoActual(empleados);
        response.setPlaza(dto);
        response.setEmpleados_historicos(hitorico);

        return response;
    }
    @Transactional(rollbackFor = Exception.class)
    public ResponseEntity<?> agregarNuevaPlaza(final NominaMotorCapitalHumanoEntity plazaRequest) throws Exception {
        try {
            String nuevoConsecutivo = folioService.generarFolio("14");
            String clavePresupuestalGenerada = plazaRequest.getClavePresupuestal() + nuevoConsecutivo;

            plazaRequest.setClavePresupuestal(clavePresupuestalGenerada);
            plazaRequest.setCons(nuevoConsecutivo);

            NominaMotorCapitalHumanoEntity plazaGuardada = null;
            PlazasResponse responseMensaje = new PlazasResponse(); 

            Optional<NominaMotorCapitalHumanoEntity> plazaTmp = capitalHumanoPlazaRepository
                    .findByClavePresupuestal(plazaRequest.getClavePresupuestal());

            if (plazaTmp.isPresent()) {
                responseMensaje.setMensaje("Error al insertar, capital humano plaza registrada previamente.");
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(responseMensaje);

            } else {
                Optional<MotorNominaClaveFederalCatEntity> catPuesto = motorNCatCveFedRepository
                        .findById(plazaRequest.getCvefed().getId());
                
                if (!catPuesto.isPresent()) {
                    responseMensaje.setMensaje(
                            "Error al insertar, no se encontro la Clave Federal especificado del Capital Humano Plaza.");
                    return ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body(responseMensaje);

                } else {
                    plazaGuardada = capitalHumanoPlazaRepository.save(plazaRequest);
                }
            }
            responseMensaje.setMensaje("Capital Humano Plaza registrada exitosamente.");
            responseMensaje.setPlaza(plazaGuardada); 

            return ResponseEntity.ok(responseMensaje); 

        } catch (Exception e) {
            log.error("Ocurrió un error en agregarNuevaPlaza: {}", e.getMessage(), e);
            throw new Exception("Ocurrió un error al guardar la Plaza", e);
        }
    }
/*
    /*
     * public NominaMotorPlazaEntity actualizarPlazaExistente(NominaMotorPlazaEntity
     * plazaRequest) throws Exception {
     * if (plazaRequest.getId() == null) {
     * throw new
     * IllegalArgumentException("Se requiere un ID para actualizar una plaza");
     * }
     * 
     * try {
     * return nominaMotorPlazaRepository.save(plazaRequest);
     * } catch (Exception e) {
     * log.error("Error al actualizar la plaza: {}", e.getMessage(), e);
     * throw new Exception("Error al actualizar la plaza", e);
     * }
     * }
     */


    
    @Transactional
    public ResponseEntity<?> putPlaza(final NominaMotorCapitalHumanoEntity request) {
        PlazasResponse responseMensaje = null;
        // FupData response = new FupData();
        try {
            responseMensaje = new PlazasResponse();
            if (request == null) {
                responseMensaje.setMensaje("El request no puede ser null");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(responseMensaje);
            }

            Optional<NominaMotorCapitalHumanoEntity> plazaExiste = capitalHumanoPlazaRepository.findById(request.getId());

            if (!plazaExiste.isEmpty()) {
                NominaMotorCapitalHumanoEntity plazaR = plazaExiste.get();

                Optional<MotorNominaClaveFederalCatEntity> catPuesto = motorNCatCveFedRepository
                        .findById(request.getCvefed().getId());
                if (!catPuesto.isPresent()) {
                    responseMensaje.setMensaje(
                            "Error al actualizar, no se encontro la Clave Federal especificado del Capital Humano Plaza.");
                    return ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body(responseMensaje);

                } else {

                    Optional<NominaMotorCapitalHumanoEntity> plazaTmp = capitalHumanoPlazaRepository
                    .findByClavePresupuestal(request.getClavePresupuestal());

                        if (plazaTmp.isPresent() &&  Long.compare( request.getId(),  plazaTmp.get().getId()) != 0 ) {

                            responseMensaje.setMensaje("Error al actualizar ( Clave Presupuestal ), capital humano plaza registrada previamente.");
                            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                                    .body(responseMensaje);

                        } else {

                                actualizarDatos(plazaR, request);
                                capitalHumanoPlazaRepository.saveAndFlush(plazaR);
                        }

                }

                responseMensaje.setMensaje("Datos del Capital Humano Plaza actualizados exitosamente.");
                return ResponseEntity.ok(responseMensaje);

            } else {
                responseMensaje.setMensaje("Error al actualizar; No se encontro el Capital Humano Plaza especificada");
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(responseMensaje);
            }

        } catch (Exception e) {
            log.error("Error inesperado en el metodo Plaza: {}", e.getMessage(), e);
            responseMensaje.setMensaje("Ocurrio un error inesperado al actualizar la plaza");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(responseMensaje);
        }
    }

    
    public ResponseEntity<?> addEmpleadoPlaza(final EmpleadoCapitalHumanoPlazaData request) {
        try {
            validarDatos(request); // Validar datos obligatorios

            NominaMotorEmpleadoCapitalHumanoPlazaEntity plaz = new NominaMotorEmpleadoCapitalHumanoPlazaEntity();
            plaz.setEmpleadoId(request.getEmpleadoId());
            plaz.setCapitalHumanoId(request.getCapitalHumanoPlazaId());
            plaz.setFechaInicio(request.getFechaInicio());
            plaz.setFechaFin(request.getFechaFin());

            NominaMotorEmpleadoCapitalHumanoPlazaEntity plazaEntity = motorEmpleadoCapitalHumanoPlazaRepo.save(plaz);

            return ResponseEntity.ok("Movimiento de empleado - capital humano plaza guardado con éxito. ID: " + plazaEntity.getId());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            log.error("Error al guardar el movimiento de empleado - capital humano  plaza : {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Ocurrió un error inesperado al guardar el movimiento de empleado - capital humano  plaza .");
        }
    }

    
    private void validarDatos(EmpleadoCapitalHumanoPlazaData emplPlaza) {
        
        if (emplPlaza.getEmpleadoId() == null) {
            throw new IllegalArgumentException("El Id del empleado es obligatorio.");
        }
        if (emplPlaza.getCapitalHumanoPlazaId() == null) {
            throw new IllegalArgumentException("El Id del capital humano plaza es obligatorio.");
        }        

        Optional<NominaMotorCapitalHumanoEntity> plaza = capitalHumanoPlazaRepository.findById(emplPlaza.getCapitalHumanoPlazaId());
        if (!plaza.isPresent()) {
            throw new IllegalArgumentException("El Id del capital humano plaza no es localizado.");
        } 

        Optional<EmpleadoEntity> empleado = empleadoRepository.findById(emplPlaza.getEmpleadoId());
        if (!empleado.isPresent()) {
            throw new IllegalArgumentException("El Id del empleado no es localizado.");
        }

        /* 
        Optional<PlazaProjection> relacionPlaza = nominaMotorPlazaRepository.datosPlazaById(emplPlaza.getPlazaId());
        if (relacionPlaza.isPresent()) {
            throw new IllegalArgumentException("La Plaza no tiene fecha final."); // fecha fin no es null
        } */
    } 

    public void actualizarDatos(NominaMotorCapitalHumanoEntity plaza, NominaMotorCapitalHumanoEntity request) {
                    plaza.setId(request.getId());
                    plaza.setClavePresupuestal(request.getClavePresupuestal());
                    plaza.setCod(request.getCod());
                    plaza.setCons(request.getCons());
                    plaza.setHoras(request.getHoras());
                    plaza.setMotivo(request.getMotivo());
                    plaza.setNivelSueldo(request.getNivelSueldo());
                    plaza.setNumero(request.getNumero());
                    plaza.setUnidad(request.getUnidad());
                    plaza.setSubUnidad(request.getSubUnidad());
                    plaza.setCvefed(request.getCvefed());

    }



    

    /**
     * Para /api/plazas (sin filtros)
     */
    public Page<?> getListaPlazas(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        // Este método devuelve Page<DatosCapitalHumanoPlazaDTO>, pero encaja en Page<?>
        return capitalHumanoPlazaRepository.getListaPlazas(pageable);
    }

    /**
     * Para /api/plazas?estatus=X
     */
    public Page<?> getListaPlazasFiltro(int page, int size, Integer estatusPlazaId) {
        Pageable pageable = PageRequest.of(page, size);
        // Este método devuelve Page<DatosPlazaCompletaProyection>, pero encaja en Page<?>
        return capitalHumanoPlazaRepository.getListaPlazasFiltro(pageable, estatusPlazaId);
    }

    /**
     * Filtrar por clave federal
     */
    public Page<DatosCapitalHumanoPlazaProyection> getListaPlazasPorClaveFederal(
            int page, int size, String claveFed) {
        Pageable pageable = PageRequest.of(page, size);
        return capitalHumanoPlazaRepository.findByClaveFederal(claveFed, pageable);
    }

    /**
     * Filtrar por clave federal
     */
    public Page<DatosCapitalHumanoPlazaProyection> getListaPlazasByRfc(
            int page, int size, String claveFed) {
        Pageable pageable = PageRequest.of(page, size);
        return capitalHumanoPlazaRepository.findByRfc(claveFed, pageable);
    }

    /**
     * Retorna todos los registros de estatus_plazas.
     */
    public List<EstatusPlazaEntity> getAllEstatusPlazas() {
        return repository.findAll();
    }
    public List<PlazaDividida> dividirPlazaManual(DividirPlazaManualRequest request) {
        //Mandarle el puesto por parametros para que lo retorne
        double totalHoras = request.getPlazas().stream().mapToDouble(PlazaAsignadaDTO::getHoras).sum();
        double totalPresupuesto = request.getPlazas().stream().mapToDouble(PlazaAsignadaDTO::getPresupuesto).sum();

        if (Double.compare(totalHoras, request.getHorasTotales()) != 0 ||
                Double.compare(totalPresupuesto, request.getPresupuestoTotal()) != 0) {
            throw new IllegalArgumentException("La suma de horas o presupuesto no coincide con el total original.");
        }

        List<PlazaDividida> resultado = new ArrayList<>();
        for (PlazaAsignadaDTO asignada : request.getPlazas()) {
            PlazaDividida nueva = new PlazaDividida(
                    asignada.getHoras(),
                    asignada.getPresupuesto(),
                    LocalDateTime.now());
            resultado.add(nueva);
        }

        return resultado;

    }

}
