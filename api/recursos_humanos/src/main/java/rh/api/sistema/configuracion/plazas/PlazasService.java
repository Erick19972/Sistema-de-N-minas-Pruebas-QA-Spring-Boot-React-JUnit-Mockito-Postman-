package rh.api.sistema.configuracion.plazas;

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
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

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
public class PlazasService {

    @Autowired
    private NominaMotorPlazaRepository nominaMotorPlazaRepository;

    @Autowired
    private EmpleadoRepository empleadoRepository;

    @Autowired
    private NominaMotorCatPuestoRepository motorNCatPuestoRepository;

    @Autowired
    private NominaMotorEmpleadoPlazaRepository motorEmpleadoPlazaRepository;

    @Autowired
    private MotorNominaCentroTrabajoRepository motorCentroTrabajoRepository;

    @Autowired
    private FolioService folioService;


    @Autowired
    private EstatusPlazaRepository repository;

    public String getPlazaById(Long id)  throws Exception{



        Optional<NominaMotorPlazaEntity> plazaTmp = nominaMotorPlazaRepository.findById(id);
        if (!plazaTmp.isPresent()) {
            throw new IllegalArgumentException("No se encontró la plaza: " + id);
        }

       DatosCatPuestosDTO puestoDto =  motorNCatPuestoRepository.getCatPuestoById(plazaTmp.get().getPuesto().getId());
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
           
    }

       // return plazaTmp.get();
       return jsonObject.toString();

    }

    public List<PlazaDTO> listaEmpleados(Long idPlaza) {

        List<PlazaProjection> projections = nominaMotorPlazaRepository.listarDatosPlazaById(idPlaza);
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

    public PlazaEmpleadoResponse getEmpleadoPlaza(Long idPlaza) {

        Optional<PlazaProjection> plaza = nominaMotorPlazaRepository.datosPlazaById(idPlaza);

        PlazaDTO dto = new PlazaDTO();
        if (plaza.isPresent()) {

            dto.setCategoria(plaza.get().getCategoria());
            dto.setPuesto(plaza.get().getPuesto());
            dto.setClaveFederal(plaza.get().getClaveFederal());
            dto.setClaveCct(plaza.get().getClaveCct());
            dto.setNombreCct(plaza.get().getNombreCct());
            dto.setPlazaPresupuestal(plaza.get().getPlazaPresupuestal());
            dto.setCodigoPago(plaza.get().getCodigoPago());
            dto.setHrs(plaza.get().getHrs());
            dto.setUnidad(plaza.get().getUnidad());
            dto.setSubUnidad(plaza.get().getSubUnidad());
        }

        List<EmpleadoPlazaProjection> empleados = empleadoRepository.getEmpleadoPlazaByIdPlaza(idPlaza);

        PlazaEmpleadoResponse response = new PlazaEmpleadoResponse();
        response.setEmpleadoActual(empleados);
        response.setPlaza(dto);

        return response;
    }

    public HistorialPlazaResponse getHistorialEmpleadosPlaza(Long idPlaza) {

        Optional<PlazaProjection> plaza = nominaMotorPlazaRepository.datosPlazaById(idPlaza);

        PlazaDTO dto = new PlazaDTO();
        if (plaza.isPresent()) {

            dto.setCategoria(plaza.get().getCategoria());
            dto.setPuesto(plaza.get().getPuesto());
            dto.setClaveFederal(plaza.get().getClaveFederal());
            dto.setClaveCct(plaza.get().getClaveCct());
            dto.setNombreCct(plaza.get().getNombreCct());
            dto.setPlazaPresupuestal(plaza.get().getPlazaPresupuestal());
            dto.setCodigoPago(plaza.get().getCodigoPago());
            dto.setHrs(plaza.get().getHrs());
            dto.setUnidad(plaza.get().getUnidad());
            dto.setSubUnidad(plaza.get().getSubUnidad());
        }

        List<EmpleadoPlazaProjection> empleados = empleadoRepository.getEmpleadoPlazaByIdPlaza(idPlaza);

        List<EmpleadoPlazaProjection> hitorico = empleadoRepository.getEmpleadosHistoricoPlazaByIdPlaza(idPlaza);

        HistorialPlazaResponse response = new HistorialPlazaResponse();
        response.setEmpleadoActual(empleados);
        response.setPlaza(dto);
        response.setEmpleados_historicos(hitorico);

        return response;
    }

    @Transactional(rollbackFor = Exception.class)
    public ResponseEntity<?> agregarNuevaPlaza(final NominaMotorPlazaEntity plazaRequest) throws Exception {
        try {
            String nuevoConsecutivo = folioService.generarFolio("14");
            String clavePresupuestalGenerada = plazaRequest.getClavePresupuestal() + nuevoConsecutivo;

            String conPlazaFromRequest = plazaRequest.getConPlaza();
            String conPlazaPadded6 = String.format("%06d", Integer.parseInt(conPlazaFromRequest));
            String conPlazaPadded7 = String.format("%07d", Integer.parseInt(conPlazaFromRequest));
            String plazaConcatGenerada = plazaRequest.getPlazaConcat() + conPlazaPadded7;

            plazaRequest.setClavePresupuestal(clavePresupuestalGenerada);
            plazaRequest.setPlazaConcat(plazaConcatGenerada);
            plazaRequest.setConPlaza(conPlazaPadded6);

            NominaMotorPlazaEntity plazaGuardada = null;
            PlazasResponse responseMensaje = new PlazasResponse(); 

            Optional<NominaMotorPlazaEntity> plazaTmp = nominaMotorPlazaRepository
                    .findByPlazaConcat(plazaRequest.getPlazaConcat());

            if (plazaTmp.isPresent()) {
                responseMensaje.setMensaje("Error al insertar, plaza registrada previamente.");
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(responseMensaje);

            } else {
                plazaGuardada = nominaMotorPlazaRepository.save(plazaRequest);
            }
            responseMensaje.setMensaje("Plaza registrada exitosamente.");
            responseMensaje.setPlaza(plazaGuardada); 

            return ResponseEntity.ok(responseMensaje); 

        } catch (Exception e) {
            log.error("Ocurrió un error en agregarNuevaPlaza: {}", e.getMessage(), e);
            throw new Exception("Ocurrió un error al guardar la Plaza", e);
        }
    }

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
    public ResponseEntity<?> putPlaza(final NominaMotorPlazaEntity request) {
        PlazasResponse responseMensaje = null;
        // FupData response = new FupData();
        try {
            responseMensaje = new PlazasResponse();
            if (request == null) {
                responseMensaje.setMensaje("El request no puede ser null");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(responseMensaje);
            }

            Optional<NominaMotorPlazaEntity> plazaExiste = nominaMotorPlazaRepository.findById(request.getId());

            if (!plazaExiste.isEmpty()) {
                NominaMotorPlazaEntity plazaR = plazaExiste.get();

                Optional<NominaMotorCatPuestoEntity> catPuesto = motorNCatPuestoRepository
                        .findById(request.getPuesto().getId());
                if (!catPuesto.isPresent()) {
                    responseMensaje.setMensaje(
                            "Error al actualizar, no se encontro el Puesto especificado de la plaza.");
                    return ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body(responseMensaje);

                } else {

                    actualizarDatos(plazaR, request);
                    nominaMotorPlazaRepository.saveAndFlush(plazaR);

                }

                responseMensaje.setMensaje("Datos de la Plaza actualizados exitosamente.");
                return ResponseEntity.ok(responseMensaje);

            } else {
                responseMensaje.setMensaje("Error al actualizar; No se encontro la plaza especificada");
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

    public ResponseEntity<?> addEmpleadoPlaza(final EmpleadoPlazaData request) {
        try {
            validarDatos(request); // Validar datos obligatorios

            NominaMotorEmpladoPlazaEntity plaz = new NominaMotorEmpladoPlazaEntity();
            plaz.setCentroTrabajoId(request.getCentroTrabajoId());
            plaz.setEmpleadoId(request.getEmpleadoId());
            plaz.setPlazaId(request.getPlazaId());
            plaz.setFechaInicio(request.getFechaInicio());
            plaz.setFechaFin(request.getFechaFin());

            NominaMotorEmpladoPlazaEntity plazaEntity = motorEmpleadoPlazaRepository.save(plaz);

            return ResponseEntity.ok("Movimiento de empleado - plaza guardado con éxito. ID: " + plazaEntity.getId());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            log.error("Error al guardar el movimiento de empleado - plaza : {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Ocurrió un error inesperado al guardar el movimiento de empleado - plaza .");
        }
    }

    private void validarDatos(EmpleadoPlazaData emplPlaza) {
        if (emplPlaza.getCentroTrabajoId() == null) {
            throw new IllegalArgumentException("El Centro de Trabajo es obligatorio.");
        }
        if (emplPlaza.getEmpleadoId() == null) {
            throw new IllegalArgumentException("El Id del empleado es obligatorio.");
        }
        if (emplPlaza.getPlazaId() == null) {
            throw new IllegalArgumentException("El Id de la plaza es obligatorio.");
        }
        /*
         * if (emplPlaza.getFechaInicio() == null) {
         * throw new IllegalArgumentException("La fecha de inicio es obligatoria.");
         * }
         */

        Optional<NominaMotorPlazaEntity> plaza = nominaMotorPlazaRepository.findById(emplPlaza.getPlazaId());
        if (!plaza.isPresent()) {
            throw new IllegalArgumentException("El Id de la plaza no es localizado.");
        } else {
            NominaMotorPlazaEntity plazaTmp = plaza.get();

        }

        Optional<EmpleadoEntity> empleado = empleadoRepository.findById(emplPlaza.getEmpleadoId());
        if (!empleado.isPresent()) {
            throw new IllegalArgumentException("El Id del empleado no es localizado.");
        }

        Optional<MotorNominaCentroTrabajoEntity> centroTrabajo = motorCentroTrabajoRepository
                .findById(emplPlaza.getCentroTrabajoId());
        if (!centroTrabajo.isPresent()) {
            throw new IllegalArgumentException("El Id del centro de trabajo no es localizado.");
        }

        Optional<PlazaProjection> relacionPlaza = nominaMotorPlazaRepository.datosPlazaById(emplPlaza.getPlazaId());
        if (relacionPlaza.isPresent()) {
            throw new IllegalArgumentException("La Plaza no tiene fecha final."); // fecha fin no es null
        }
    }

    public void actualizarDatos(NominaMotorPlazaEntity plaza, NominaMotorPlazaEntity request) {
        plaza.setPuesto(request.getPuesto());// setPuestoId(request.getPuestoId());
        plaza.setCentroTrabajo(request.getCentroTrabajo());
        plaza.setClavePresupuestal(request.getClavePresupuestal());
        plaza.setConPlaza(request.getConPlaza());
        plaza.setHoras(request.getHoras());
        plaza.setCategoriaPuesto(request.getCategoriaPuesto());
        plaza.setCodigoPago(request.getCodigoPago());
        plaza.setUnidad(request.getUnidad());
        plaza.setSubUnidad(request.getSubUnidad());
        plaza.setPlazaConcat(request.getPlazaConcat());

    }


    public Page<DatosPlazaCompletaProyection> getListaPlazasPorCentroTrabajo(
            int page, int size, String claveCct) {
        Pageable pageable = PageRequest.of(page, size);
        return nominaMotorPlazaRepository.findByCentroTrabajoClaveCct(claveCct, pageable);
    }

    /**
     * Para /api/plazas?estatus=X
     */
    public Page<?> getListaPlazasFiltro(int page, int size, Integer estatusPlazaId) {
        Pageable pageable = PageRequest.of(page, size);
        // Este método devuelve Page<DatosPlazaCompletaProyection>, pero encaja en Page<?>
        return nominaMotorPlazaRepository.getListaPlazasFiltro(pageable, estatusPlazaId);
    }

    /**
     * Para /api/plazas?tipo-plaza=X
     */
    public Page<?> getListaPlazasPorTipo(int page, int size, String tipoPlaza) {
        Pageable pageable = PageRequest.of(page, size);
        // Este método devuelve Page<DatosPlazaCompletaProyection>, pero encaja en Page<?>
        return nominaMotorPlazaRepository.getListaPorTipoPlaza(pageable, tipoPlaza);
    }

    /**
     * Para /api/plazas (sin filtros)
     */
      public Page<DatosPlazaCompletaProyection> getListaPlazas(int page, int size, Integer estatusId, String claveCct, String puestoName, String claveFed, String tipoPlaza) {
        Pageable pageable = PageRequest.of(page, size);
        return nominaMotorPlazaRepository.findPlazasByMultiFilter(estatusId, claveCct, puestoName, claveFed, tipoPlaza, pageable);
    }

    /**
     * Filtrar por nombre de puesto
     */
    public Page<DatosPlazaCompletaProyection> getListaPlazasPorPuesto(
            int page, int size, String puestoName) {
        Pageable pageable = PageRequest.of(page, size);
        return nominaMotorPlazaRepository.findByPuesto(puestoName, pageable);
    }

    /**
     * Filtrar por clave federal
     */
    public Page<DatosPlazaCompletaProyection> getListaPlazasPorClaveFederal(
            int page, int size, String claveFed) {
        Pageable pageable = PageRequest.of(page, size);
        return nominaMotorPlazaRepository.findByClaveFederal(claveFed, pageable);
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
