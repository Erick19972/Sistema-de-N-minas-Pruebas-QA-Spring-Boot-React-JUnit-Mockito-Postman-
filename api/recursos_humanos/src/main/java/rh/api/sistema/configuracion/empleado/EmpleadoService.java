package rh.api.sistema.configuracion.empleado;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;
import rh.api.sistema.configuracion.capital_humano.dtos.DatosCapitalHumanoPlazaDTO;
import rh.api.sistema.configuracion.capital_humano.dtos.DatosCapitalHumanoPlazaProyection;
import rh.api.sistema.configuracion.empleado.dto.CrearEmpleadoInterinoRequest;
import rh.api.sistema.configuracion.empleado.dto.EmpleadoPlazaBusquedaDTO;
import rh.api.sistema.configuracion.empleado.interfaces.EmpleadoCapitalHumanoPlazaHistoricoResponse;
import rh.api.sistema.configuracion.empleado.interfaces.EmpleadoCapitalHumanoPlazaResponse;
import rh.api.sistema.configuracion.empleado.interfaces.EmpleadoPlazaConceptosResponse;
import rh.api.sistema.configuracion.empleado.interfaces.EmpleadoPlazaHistoricoResponse;
import rh.api.sistema.configuracion.empleado.interfaces.EmpleadoPlazaResponse;
import rh.api.sistema.configuracion.nomina_concepto_percepciones.interfaces.PercepcionesTabuladorBaseConPlanDTO;
import rh.api.sistema.configuracion.nomina_concepto_percepciones.interfaces.PercepcionesTabuladorBaseConPlanProjection;
import rh.api.sistema.configuracion.nomina_motor_cat_puestos.NominaMotorCatPuestosService;
import rh.api.sistema.configuracion.nomina_motor_cat_puestos.dtos.DatosCatPuestosDTO;
import rh.api.sistema.configuracion.nomina_motor_cat_puestos.dtos.DatosPuestosResponse;
import rh.api.sistema.configuracion.plazas.interfaces.EmpleadoPlazaDTO;
import rh.api.sistema.configuracion.plazas.interfaces.PlazaEmpleadoProjection;
import rh.core.exception.ApiException;
import rh.core.persistence.model.*;
import rh.core.persistence.repository.*;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Slf4j
public class EmpleadoService {

    @Autowired
    private EmpleadoRepository empleadoRepository;

    @Autowired
    private NominaMotorPlazaRepository nominaMotorPlazaRepo;

    @Autowired
    private NominaConceptoPercepcionesRepository nominaConceptoPercepcionesRepository;

    @Autowired
    private NominaMotorCatPuestosService nomMotCatPuestosService;

    @Autowired
    private NominaMotorCatPuestoRepository motorNCatPuestoRepository;

    @Autowired
    private NominaMotorEmpladoPlazaFullInfoRepository nominaMotorEmpladoPlazaFullInfoRepository;

    @Autowired
    private NominaMotorCapitalHumanoRepository nominaMotorCapitalHumanoRepo;

    @Autowired
    private PersonaRepository personaRepository;

    private static final String TIPO_EMPLEADO_DEFAULT = "II";

    public EmpleadoEntity agregarNuevoEmpleado(final EmpleadoEntity empleadoRequest) throws Exception {
        try {
            return empleadoRepository.save(empleadoRequest);
        } catch (Exception e) {
            log.error("Ocurrió un error en agregarNuevoEmpleado: {}", e.getMessage(), e);
            throw new Exception("Ocurrió un error al guardar al Empleado", e);
        }
    }

    public EmpleadoEntity actualizarEmpleadoExistente(EmpleadoEntity empleadoRequest) throws Exception {
        if (empleadoRequest.getIdNumeroEmpleado() == null) {
            throw new IllegalArgumentException("Se requiere un ID para actualizar un empleado");
        }

        try {
            return empleadoRepository.save(empleadoRequest);
        } catch (Exception e) {
            log.error("Error al actualizar empleado: {}", e.getMessage(), e);
            throw new Exception("Error al actualizar empleado", e);
        }
    }

    public Optional<EmpleadoEntity> buscarPorIdPersona(Integer idPersona) {
        return empleadoRepository.findByIdPersona(idPersona);
    }

    public ResponseEntity<?> obtenerEmpleadoPorId(final Integer idNumeroEmpleado) {
        if (idNumeroEmpleado == null) {
            throw new IllegalArgumentException("El numero de empleado no puede ser null");
        }

        try {
            Optional<EmpleadoEntity> resultE = empleadoRepository.findById(idNumeroEmpleado);

            EmpleadoEntity empleado = resultE.orElseThrow(
                    () -> new ApiException("No se encontraron datos para el Numero de empleado" + idNumeroEmpleado));

            return ResponseEntity.ok(empleado);

        } catch (Exception e) {
            log.error("Ocurrio un error inesperado: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Ocurrio un error inesperado");
        }
    }

    /**
     * Busca empleados aplicando filtros dinámicos sobre: - nombre y rfc (desde
     * PersonaEntity via JOIN) - numeroEmpleado (directo en EmpleadoEntity)
     */
    public Page<EmpleadoEntity> obtenerEmpleados(
            Pageable pageable,
            String nombre,
            String rfc,
            String numEmpleado,
            String tipoEmpleado) throws Exception {
        try {
            Specification<EmpleadoEntity> spec = (root, query, cb) -> {
                Join<EmpleadoEntity, PersonaEntity> persona = root.join("persona", JoinType.INNER);

                List<Predicate> predicates = new ArrayList<>();

                if (numEmpleado != null && !numEmpleado.isBlank()) {
                    predicates.add(cb.like(
                            cb.lower(root.get("numeroEmpleado")),
                            "%" + numEmpleado.toLowerCase() + "%"));
                }
                
                if (rfc != null && !rfc.isBlank()) {
                    predicates.add(cb.like(
                            cb.lower(persona.get("rfc")),
                            "%" + rfc.toLowerCase() + "%"));
                }
                
                if (nombre != null && !nombre.isBlank()) {
                    predicates.add(cb.like(
                            cb.lower(
                                    cb.concat(
                                            cb.concat(persona.get("nombre"), " "),
                                            cb.concat(
                                                    cb.concat(persona.get("primerApellido"), " "),
                                                    persona.get("segundoApellido")))),
                            "%" + nombre.toLowerCase() + "%"));
                }

                if (tipoEmpleado != null && !tipoEmpleado.isBlank()) {
                    predicates.add(cb.equal(
                            root.get("tipoEmpleado"), 
                            tipoEmpleado));
                }

                return cb.and(predicates.toArray(new Predicate[0]));
            };

            if (pageable == null) {
                List<EmpleadoEntity> lista = empleadoRepository.findAll(spec,
                        Sort.by(Sort.Direction.DESC, "idNumeroEmpleado"));
                return new PageImpl<>(lista);
            } else {
                Pageable sortedPageable = PageRequest.of(
                        pageable.getPageNumber(),
                        pageable.getPageSize(),
                        Sort.by(Sort.Direction.DESC, "idNumeroEmpleado"));
                return empleadoRepository.findAll(spec, sortedPageable);
            }
        } catch (Exception e) {
            log.error("Error al obtener empleados con filtros: {}", e.getMessage(), e);
            throw new Exception("Ocurrió un error al consultar empleados", e);
        }
    }

    public ResponseEntity<?> obtenerEmpleadosCentroTrabajo(String centroTrabajo) {
        List<NominaMotorEmpladoPlazaFullInfoEntity> lstEmpleados = nominaMotorEmpladoPlazaFullInfoRepository
                .getEmpleadosPorCentroTrabajo(centroTrabajo);
        return ResponseEntity.ok(lstEmpleados);
    }

    public ResponseEntity<?> actualizarDatosPersonales(Integer idEmpleado, EmpleadoEntity empleadoRequest) {
        if (idEmpleado == null || empleadoRequest == null) {
            throw new IllegalArgumentException("El ID del empleado y los datos no pueden ser nulos");
        }

        try {
            Optional<EmpleadoEntity> empleadoOpt = empleadoRepository.findById(idEmpleado);

            if (empleadoOpt.isEmpty()) {
                throw new ApiException("Empleado no encontrado con ID: " + idEmpleado);
            }

            EmpleadoEntity empleado = empleadoOpt.get();

            // Validaciones
            if (empleadoRequest.getEmail() != null
                    && !empleadoRequest.getEmail().matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,6}$")) {
                throw new ApiException("Formato de correo inválido");
            }
            if (empleadoRequest.getTelefono() != null && !empleadoRequest.getTelefono().matches("^\\d{10}$")) {
                throw new ApiException("El teléfono debe tener 10 dígitos");
            }

            // Actualización de datos
            empleado.setEmail(empleadoRequest.getEmail());
            empleado.setTelefono(empleadoRequest.getTelefono());
            empleado.setEstadoCivilId(empleadoRequest.getEstadoCivilId());
            empleado.setGeneroId(empleadoRequest.getGeneroId());

            EmpleadoEntity empleadoActualizado = empleadoRepository.save(empleado);

            Map<String, Object> response = new HashMap<>();
            response.put("mensaje", "Datos personales actualizados exitosamente");
            response.put("empleado", empleadoActualizado);
            return ResponseEntity.ok(response);

        } catch (ApiException e) {
            log.error("Error al actualizar datos personales: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            log.error("Error inesperado al actualizar datos personales: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error al actualizar datos personales");
        }
    }

    public ResponseEntity<?> actualizarCurriculum(Integer idEmpleado, EmpleadoEntity empleadoRequest) {
        if (idEmpleado == null || empleadoRequest == null) {
            throw new IllegalArgumentException("El ID del empleado y los datos no pueden ser nulos");
        }

        try {
            Optional<EmpleadoEntity> empleadoOpt = empleadoRepository.findById(idEmpleado);

            if (empleadoOpt.isEmpty()) {
                throw new ApiException("Empleado no encontrado con ID: " + idEmpleado);
            }

            EmpleadoEntity empleado = empleadoOpt.get();

            // Validaciones
            if (empleadoRequest.getAnioEgreso() != null
                    && (empleadoRequest.getAnioEgreso() < 1900 || empleadoRequest.getAnioEgreso() > 2025)) {
                throw new ApiException("Año de egreso inválido");
            }
            if (empleadoRequest.getNivelMaximoDeEstudiosId() == null) {
                throw new ApiException("Debe indicar el nivel máximo de estudios");
            }

            // Actualización de currículum
            empleado.setAnioEgreso(empleadoRequest.getAnioEgreso());
            empleado.setNivelMaximoDeEstudiosId(empleadoRequest.getNivelMaximoDeEstudiosId());
            empleado.setEscuelaEgreso(empleadoRequest.getEscuelaEgreso());
            empleado.setCedula(empleadoRequest.getCedula());

            EmpleadoEntity empleadoActualizado = empleadoRepository.save(empleado);

            Map<String, Object> response = new HashMap<>();
            response.put("mensaje", "Currículum actualizado exitosamente");
            response.put("empleado", empleadoActualizado);
            return ResponseEntity.ok(response);

        } catch (ApiException e) {
            log.error("Error al actualizar currículum: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            log.error("Error inesperado al actualizar currículum: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error al actualizar currículum");
        }
    }

    public EmpleadoPlazaResponse getPlazasEmpleado(Integer idEmpelado) {

        EmpleadoEntity empleado = null;
        try {
            Optional<EmpleadoEntity> resultE = empleadoRepository.findById(idEmpelado);

            empleado = resultE.orElseThrow(
                    () -> new ApiException("No se encontraron datos para el Numero de empleado" + idEmpelado));
        } catch (Exception e) {
            log.error("Ocurrio un error inesperado: {}", e.getMessage(), e);
        }

        List<PlazaEmpleadoProjection> plazas = (List<PlazaEmpleadoProjection>) nominaMotorPlazaRepo
                .getPlazasByEmpleadoId(idEmpelado);

        EmpleadoPlazaResponse response = new EmpleadoPlazaResponse();
        response.setEmpleado(empleado);
        response.setPlazas_actuales(getDatosPlazas(plazas));

        return response;
    }

    public EmpleadoCapitalHumanoPlazaResponse getCapitalHumanoPlazasEmpleado(Integer idEmpelado) {

        EmpleadoEntity empleado = null;
        try {
            Optional<EmpleadoEntity> resultE = empleadoRepository.findById(idEmpelado);

            empleado = resultE.orElseThrow(
                    () -> new ApiException("No se encontraron datos para el Numero de empleado" + idEmpelado));
        } catch (Exception e) {
            log.error("Ocurrio un error inesperado: {}", e.getMessage(), e);
        }

        List<DatosCapitalHumanoPlazaProyection> plazas = (List<DatosCapitalHumanoPlazaProyection>) nominaMotorCapitalHumanoRepo
                .datosCapitalHumanoPlazaByEmpleadoId(idEmpelado);

        EmpleadoCapitalHumanoPlazaResponse response = new EmpleadoCapitalHumanoPlazaResponse();
        response.setEmpleado(empleado);
        response.setPlazas_actuales(getDatosCapitalHumanoPlazas(plazas));

        return response;
    }

    public EmpleadoPlazaHistoricoResponse getPlazasEmpleadoHistorico(Integer idEmpelado) {

        EmpleadoEntity empleado = null;
        try {
            Optional<EmpleadoEntity> resultE = empleadoRepository.findById(idEmpelado);

            empleado = resultE.orElseThrow(
                    () -> new ApiException("No se encontraron datos para el Numero de empleado" + idEmpelado));
        } catch (Exception e) {
            log.error("Ocurrio un error inesperado: {}", e.getMessage(), e);
        }

        List<PlazaEmpleadoProjection> plazas = (List<PlazaEmpleadoProjection>) nominaMotorPlazaRepo
                .getPlazasByEmpleadoId(idEmpelado);

        List<PlazaEmpleadoProjection> historico = (List<PlazaEmpleadoProjection>) nominaMotorPlazaRepo
                .getPlazasHistoricoByEmpleadoId(idEmpelado);

        EmpleadoPlazaHistoricoResponse response = new EmpleadoPlazaHistoricoResponse();
        response.setEmpleado(empleado);
        response.setPlazas_actuales(getDatosPlazas(plazas));
        response.setPlazas_historicas(historico);

        return response;
    }

    public EmpleadoCapitalHumanoPlazaHistoricoResponse getCapitalHumanoPlazasEmpleadoHistorico(Integer idEmpelado) {

        EmpleadoEntity empleado = null;
        try {
            Optional<EmpleadoEntity> resultE = empleadoRepository.findById(idEmpelado);

            empleado = resultE.orElseThrow(
                    () -> new ApiException("No se encontraron datos para el Numero de empleado" + idEmpelado));
        } catch (Exception e) {
            log.error("Ocurrio un error inesperado: {}", e.getMessage(), e);
        }

        List<DatosCapitalHumanoPlazaProyection> plazas = (List<DatosCapitalHumanoPlazaProyection>) nominaMotorCapitalHumanoRepo
                .datosCapitalHumanoPlazaByEmpleadoId(idEmpelado);

        List<DatosCapitalHumanoPlazaProyection> historico = (List<DatosCapitalHumanoPlazaProyection>) nominaMotorCapitalHumanoRepo
                .datosCapitalHumanoPlazaHistoricoByEmpleadoId(idEmpelado);

        EmpleadoCapitalHumanoPlazaHistoricoResponse response = new EmpleadoCapitalHumanoPlazaHistoricoResponse();
        response.setEmpleado(empleado);
        response.setPlazas_actuales(getDatosCapitalHumanoPlazas(plazas));
        response.setPlazas_historicas(historico);

        return response;
    }

    public EmpleadoPlazaConceptosResponse getConceptosPlazasEmpleado(Integer idEmpelado) {

        EmpleadoEntity empleado = null;
        try {
            Optional<EmpleadoEntity> resultE = empleadoRepository.findById(idEmpelado);

            empleado = resultE.orElseThrow(
                    () -> new ApiException("No se encontraron datos para el Numero de empleado" + idEmpelado));
        } catch (Exception e) {
            log.error("Ocurrio un error inesperado: {}", e.getMessage(), e);
        }

        List<PlazaEmpleadoProjection> plazas = (List<PlazaEmpleadoProjection>) nominaMotorPlazaRepo
                .getPlazasByEmpleadoId(idEmpelado);

        // List<PlazaEmpleadoProjection> historico = (List<PlazaEmpleadoProjection>)
        // nominaMotorPlazaRepo.getPlazasHistoricoByEmpleadoId(idEmpelado);

        EmpleadoPlazaConceptosResponse response = new EmpleadoPlazaConceptosResponse();
        response.setEmpleado(empleado);
        response.setPlazas_actuales(getDatosPlazas(plazas));

        List<PercepcionesTabuladorBaseConPlanDTO> percepciones = new ArrayList();
        for (int i = 0; i < plazas.size(); i++) {

            NominaMotorCatPuestoEntity catPuesto = nomMotCatPuestosService
                    .getCatPuestoById(plazas.get(i).getPuestoId());

            List<PercepcionesTabuladorBaseConPlanProjection> projections = nominaConceptoPercepcionesRepository
                    .listarPercepcionesPorFiltro(catPuesto.getCategoriaId(), catPuesto.getClaveFederalId(),
                            catPuesto.getPuestoId());

            percepciones.addAll(getDatos(projections, plazas.get(i).getId()));
            // List<PercepcionesTabuladorBaseConPlanDTO> percepTmp = getDatos(projections,
            // plazas.get(0).getId());
        }

        response.setConceptos_plaza(percepciones);

        return response;
    }

    public List<PercepcionesTabuladorBaseConPlanDTO> getDatos(
            List<PercepcionesTabuladorBaseConPlanProjection> projections, Long plazaId) {

        return projections.stream().map(projection -> {
            PercepcionesTabuladorBaseConPlanDTO dto = new PercepcionesTabuladorBaseConPlanDTO();
            dto.setPuesto(projection.getPuesto());
            dto.setClaveFederal(projection.getClaveFederal());
            dto.setCategoria(projection.getCategoria());
            dto.setMonto(projection.getMonto());
            dto.setDescripcion(projection.getDescripcion());
            dto.setPeriodicidad(projection.getPeriodicidad());
            dto.setTipo(projection.getTipo());
            dto.setFormulaDescripcion(projection.getFormulaDescripcion());
            dto.setGravaISR(projection.getGravaISR());
            dto.setCodigoEstatal(projection.getCodigoEstatal());
            dto.setCodigoFederal(projection.getCodigoFederal());
            dto.setPlazaId(plazaId);
            return dto;
        }).collect(Collectors.toList());
    }

    public List<DatosCapitalHumanoPlazaDTO> getDatosCapitalHumanoPlazas(
            List<DatosCapitalHumanoPlazaProyection> projections) {

        return projections.stream().map(projection -> {
            DatosCapitalHumanoPlazaDTO dto = new DatosCapitalHumanoPlazaDTO();

            dto.setPlaza_id(projection.getPlaza_id());
            dto.setClavePresupuestal(projection.getClavePresupuestal());
            dto.setCod(projection.getCod());
            dto.setCons(projection.getCons());
            dto.setHoras(projection.getHoras());
            dto.setMotivo(projection.getMotivo());
            dto.setNivel_sueldo(projection.getNivel_Sueldo());
            dto.setNumero(projection.getNumero());
            dto.setUnidad(projection.getUnidad());
            dto.setSubUnidad(projection.getSubUnidad());
            dto.setCve_fed_id(projection.getCve_Fed_Id());
            dto.setCvefed(projection.getCvefed());

            return dto;
        }).collect(Collectors.toList());
    }

    public List<EmpleadoPlazaDTO> getDatosPlazas(List<PlazaEmpleadoProjection> projections) {

        return projections.stream().map(projection -> {
            EmpleadoPlazaDTO dto = new EmpleadoPlazaDTO();
            dto.setId(projection.getId());
            DatosCatPuestosDTO puestoDto = motorNCatPuestoRepository.getCatPuestoById(projection.getPuestoId());
            DatosPuestosResponse puest = new DatosPuestosResponse();
            if (puestoDto != null) {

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
            }
            dto.setPuesto(puest);
            dto.setPlazaConcat(projection.getPlazaConcat());
            dto.setClaveCct(projection.getClaveCct());
            dto.setClavePresupuestal(projection.getClavePresupuestal());
            dto.setConPlaza(projection.getConPlaza());
            dto.setHoras(projection.getHoras());
            dto.setCategoriaPuesto(projection.getCategoriaPuesto());
            dto.setSubUnidad(projection.getSubUnidad());
            dto.setCodigoPago(projection.getCodigoPago());
            dto.setUnidad(projection.getUnidad());
            dto.setDesde(projection.getDesde());
            dto.setHasta(projection.getHasta());
            dto.setRegion(projection.getRegion());
            return dto;
        }).collect(Collectors.toList());
    }

    public List<EmpleadoPlazaBusquedaDTO> buscarEmpleados(String criterio) {
        if (criterio == null || criterio.isBlank()) {
            return new ArrayList<>();
        }

        Specification<EmpleadoEntity> spec = (root, query, cb) -> {
            Join<EmpleadoEntity, PersonaEntity> personaJoin = root.join("persona", JoinType.LEFT);
            String pattern = "%" + criterio.toLowerCase() + "%";

            Predicate rfcPredicate = cb.like(cb.lower(personaJoin.get("rfc")), pattern);
            Predicate nombrePredicate = cb.like(cb.lower(
                    cb.concat(
                            cb.concat(personaJoin.get("nombre"), " "),
                            personaJoin.get("primerApellido"))),
                    pattern);
            Predicate numeroEmpleadoPredicate = cb.like(cb.lower(root.get("numeroEmpleado")), pattern);

            return cb.or(rfcPredicate, nombrePredicate, numeroEmpleadoPredicate);
        };

        List<EmpleadoEntity> empleadosEncontrados = empleadoRepository.findAll(spec);

        return empleadosEncontrados.stream().map(empleado -> {
            EmpleadoPlazaBusquedaDTO dto = new EmpleadoPlazaBusquedaDTO();
            dto.setEmpleado(empleado);

            List<PlazaEmpleadoProjection> plazasProjection = nominaMotorPlazaRepo
                    .getPlazasByEmpleadoId(empleado.getIdNumeroEmpleado());
            List<EmpleadoPlazaDTO> plazasDTO = getDatosPlazas(plazasProjection);
            dto.setPlazas(plazasDTO);

            return dto;
        }).collect(Collectors.toList());
    }

    @Transactional
    public ResponseEntity<?> crearInterino(CrearEmpleadoInterinoRequest req) {
        String err = validar(req);
        if (err != null)
            return ResponseEntity.badRequest().body(Map.of("error", err));

        try {
            // 1) Crear Persona
            PersonaEntity persona = new PersonaEntity();
            persona.setNombre(req.getNombre());
            persona.setPrimerApellido(req.getPrimerApellido());
            persona.setSegundoApellido(req.getSegundoApellido());
            persona.setRfc(req.getRfc());
            persona.setTipoPersona(TipoPersona.FISICA);

            persona = personaRepository.save(persona);

            // 2) Crear Empleado
            EmpleadoEntity emp = new EmpleadoEntity();
            emp.setPersona(persona);
            emp.setNumeroEmpleado(req.getNumeroEmpleado());
            emp.setNSS(req.getNss());
            emp.setEstudios(req.getEstudios());
            emp.setCuentaClabe(req.getCuentaClabe());
            emp.setMetodoPago(req.getMetodoPago());
            emp.setBanco(req.getBanco());
            emp.setTipoEmpleado(TIPO_EMPLEADO_DEFAULT);
            emp.setFolioCredencial("PENDIENTE");

            EmpleadoEntity saved = empleadoRepository.save(emp);

            return ResponseEntity.ok(Map.of(
                    "mensaje", "Empleado interino creado correctamente.",
                    "idNumeroEmpleado", saved.getIdNumeroEmpleado(),
                    "idPersona", saved.getPersona() != null ? saved.getPersona().getIdPersona() : null,
                    "tipoEmpleado", saved.getTipoEmpleado()));
        } catch (Exception e) {
            log.error("Error al crear empleado interino: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error al crear el empleado interino."));
        }
    }

    private String validar(CrearEmpleadoInterinoRequest r) {
        if (r.getNombre() == null || r.getNombre().isBlank())
            return "El nombre es obligatorio.";
        if (r.getPrimerApellido() == null || r.getPrimerApellido().isBlank())
            return "El primerApellido es obligatorio.";
        if (r.getSegundoApellido() == null || r.getSegundoApellido().isBlank())
            return "El segundoApellido es obligatorio.";
        if (r.getRfc() == null || r.getRfc().isBlank())
            return "El RFC es obligatorio.";
        if (r.getNumeroEmpleado() == null || r.getNumeroEmpleado().isBlank())
            return "El numeroEmpleado es obligatorio.";
        return null;
    }

    @Transactional
    public ResponseEntity<?> actualizarEmpleado(Integer idEmpleado, EmpleadoEntity req) {
        if (idEmpleado == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "El idEmpleado es obligatorio"));
        }
        try {
            EmpleadoEntity entity = empleadoRepository.findById(idEmpleado)
                    .orElseThrow(() -> new ApiException("Empleado no encontrado con ID: " + idEmpleado));

            if (req.getEmail() != null &&
                    !req.getEmail().matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,6}$")) {
                return ResponseEntity.badRequest().body(Map.of("error", "Formato de correo inválido"));
            }
            if (req.getTelefono() != null && !req.getTelefono().matches("^\\d{10}$")) {
                return ResponseEntity.badRequest().body(Map.of("error", "El teléfono debe tener 10 dígitos"));
            }
            if (req.getCURP() != null && req.getCURP().length() != 18) {
                return ResponseEntity.badRequest().body(Map.of("error", "La CURP debe tener 18 caracteres"));
            }
            if (req.getNSS() != null && !req.getNSS().matches("^\\d{11}$")) {
                return ResponseEntity.badRequest().body(Map.of("error", "El NSS debe tener 11 dígitos"));
            }
            if (req.getAnioEgreso() != null &&
                    (req.getAnioEgreso() < 1900 || req.getAnioEgreso() > 2100)) {
                return ResponseEntity.badRequest().body(Map.of("error", "Año de egreso inválido"));
            }

            if (req.getCedula() != null)
                entity.setCedula(req.getCedula());
            if (req.getAnioEgreso() != null)
                entity.setAnioEgreso(req.getAnioEgreso());
            if (req.getNivelMaximoDeEstudiosId() != null)
                entity.setNivelMaximoDeEstudiosId(req.getNivelMaximoDeEstudiosId());
            if (req.getEscuelaEgreso() != null)
                entity.setEscuelaEgreso(req.getEscuelaEgreso());
            if (req.getArea() != null)
                entity.setArea(req.getArea());
            if (req.getActInact() != null)
                entity.setActInact(req.getActInact());
            if (req.getEmail() != null)
                entity.setEmail(req.getEmail());
            if (req.getTelefono() != null)
                entity.setTelefono(req.getTelefono());
            if (req.getNSS() != null)
                entity.setNSS(req.getNSS());
            if (req.getCURP() != null)
                entity.setCURP(req.getCURP());
            if (req.getGeneroId() != null)
                entity.setGeneroId(req.getGeneroId());
            if (req.getEstadoCivilId() != null)
                entity.setEstadoCivilId(req.getEstadoCivilId());
            if (req.getFiliacionId() != null)
                entity.setFiliacionId(req.getFiliacionId());
            if (req.getFolioCredencial() != null)
                entity.setFolioCredencial(req.getFolioCredencial());
            if (req.getNumeroEmpleado() != null)
                entity.setNumeroEmpleado(req.getNumeroEmpleado());
            if (req.getTipoEmpleado() != null)
                entity.setTipoEmpleado(req.getTipoEmpleado());
            if (req.getCuentaClabe() != null)
                entity.setCuentaClabe(req.getCuentaClabe());
            if (req.getMetodoPago() != null)
                entity.setMetodoPago(req.getMetodoPago());
            if (req.getBanco() != null)
                entity.setBanco(req.getBanco());
            if (req.getEstudios() != null)
                entity.setEstudios(req.getEstudios());

            if (req.getPersona() != null && req.getPersona().getIdPersona() != null) {
                Integer idPersonaNuevo = req.getPersona().getIdPersona();
                PersonaEntity persona = personaRepository.findById(idPersonaNuevo)
                        .orElseThrow(() -> new ApiException("Persona no encontrada con ID: " + idPersonaNuevo));
                entity.setPersona(persona);
            }

            EmpleadoEntity actualizado = empleadoRepository.save(entity);

            return ResponseEntity.ok(Map.of(
                    "mensaje", "Empleado actualizado correctamente",
                    "empleado", actualizado));
        } catch (ApiException e) {
            log.error("Error de negocio al actualizar empleado: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            log.error("Error inesperado al actualizar empleado: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error al actualizar el empleado"));
        }
    }

}