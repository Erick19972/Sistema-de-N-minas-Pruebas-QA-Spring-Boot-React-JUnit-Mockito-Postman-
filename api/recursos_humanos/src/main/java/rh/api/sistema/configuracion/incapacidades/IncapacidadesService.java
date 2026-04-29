package rh.api.sistema.configuracion.incapacidades;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rh.api.sistema.configuracion.incapacidades.dtos.EmpleadoResumenDTO;
import rh.api.sistema.configuracion.incapacidades.dtos.IncapacidadResponse;
import rh.api.sistema.configuracion.incapacidades.dtos.PersonaResumenDTO;
import rh.api.sistema.configuracion.incapacidades.dtos.PuestoResumenDTO;
import rh.core.persistence.model.EmpleadoEntity;
import rh.core.persistence.model.IncapacidadesEntity;
import rh.core.persistence.model.PersonaEntity;
import rh.core.persistence.model.PuestoEntity;
import rh.core.persistence.repository.EmpleadoRepository;
import rh.core.persistence.repository.IncapacidadesRepository;
import rh.core.persistence.repository.MotorNominaPuestoRepository;
import rh.core.persistence.repository.PuestoRepository;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Slf4j
public class IncapacidadesService {

    @Autowired
    private IncapacidadesRepository repo;
    @Autowired private EmpleadoRepository empleadoRepo;
    @Autowired private PuestoRepository puestoRepo;

    @Transactional
    public ResponseEntity<?> crear(IncapacidadesEntity req) {
        try {
            String valid = validar(req);
            if (valid != null) {
                return ResponseEntity.badRequest().body(Map.of("error", valid));
            }
            if (req.getDiasIncapacidad() == null && req.getDesde() != null && req.getHasta() != null) {
                req.setDiasIncapacidad(calcularDias(req.getDesde(), req.getHasta()));
            }
            IncapacidadesEntity saved = repo.save(req);
            return ResponseEntity.ok(Map.of(
                    "mensaje", "Incapacidad creada correctamente.",
                    "id", saved.getId()
            ));
        } catch (Exception e) {
            log.error("Error al crear incapacidad: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error al crear la incapacidad."));
        }
    }

    @Transactional
    public ResponseEntity<?> actualizar(IncapacidadesEntity req) {
        try {
            if (req.getId() == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "El ID es requerido para actualizar."));
            }
            Optional<IncapacidadesEntity> opt = repo.findById(req.getId());
            if (opt.isEmpty()) {
                return ResponseEntity.status(404).body(Map.of("error", "No existe incapacidad con ID " + req.getId()));
            }

            String valid = validar(req);
            if (valid != null) {
                return ResponseEntity.badRequest().body(Map.of("error", valid));
            }

            IncapacidadesEntity ent = opt.get();
            ent.setEmpleadoTitularId(req.getEmpleadoTitularId());
            ent.setPuestoId(req.getPuestoId());
            ent.setEmpleadoInternoId(req.getEmpleadoInternoId());
            ent.setPuestoInternoId(req.getPuestoInternoId());
            ent.setClaveCCT(req.getClaveCCT());
            ent.setNumeroSerieIncapacidad(req.getNumeroSerieIncapacidad());
            ent.setDesde(req.getDesde());
            ent.setHasta(req.getHasta());

            if (req.getDiasIncapacidad() != null) {
                ent.setDiasIncapacidad(req.getDiasIncapacidad());
            } else if (ent.getDesde() != null && ent.getHasta() != null) {
                ent.setDiasIncapacidad(calcularDias(ent.getDesde(), ent.getHasta()));
            }

            repo.save(ent);
            return ResponseEntity.ok(Map.of("mensaje", "Incapacidad actualizada correctamente.", "id", ent.getId()));
        } catch (Exception e) {
            log.error("Error al actualizar incapacidad: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error al actualizar la incapacidad."));
        }
    }

    @Transactional
    public ResponseEntity<?> eliminar(Integer id) {
        try {
            if (!repo.existsById(id)) {
                return ResponseEntity.status(404).body(Map.of("error", "No existe incapacidad con ID " + id));
            }
            repo.deleteById(id);
            return ResponseEntity.ok(Map.of("mensaje", "Incapacidad eliminada correctamente.", "idEliminado", id));
        } catch (Exception e) {
            log.error("Error al eliminar incapacidad: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error al eliminar la incapacidad."));
        }
    }

    @Transactional(readOnly = true)
    public ResponseEntity<?> obtenerPorId(Integer id) {
        try {
            Optional<IncapacidadesEntity> opt = repo.findById(id);
            if (opt.isEmpty()) {
                return ResponseEntity.status(404)
                        .body(Map.of("mensaje", "No se encontró la incapacidad."));
            }

            IncapacidadesEntity e = opt.get();

            Set<Integer> empIds = new HashSet<>();
            if (e.getEmpleadoTitularId() != null) empIds.add(e.getEmpleadoTitularId());
            if (e.getEmpleadoInternoId() != null) empIds.add(e.getEmpleadoInternoId());

            Set<Integer> puestoIds = new HashSet<>();
            if (e.getPuestoId() != null) puestoIds.add(e.getPuestoId());
            if (e.getPuestoInternoId() != null) puestoIds.add(e.getPuestoInternoId());

            Map<Integer, EmpleadoEntity> empMap = empleadoRepo.findAllById(empIds)
                    .stream().collect(Collectors.toMap(EmpleadoEntity::getIdNumeroEmpleado, Function.identity()));

            Map<Integer, PuestoEntity> puestoMap = puestoRepo.findAllById(puestoIds)
                    .stream().collect(Collectors.toMap(PuestoEntity::getId, Function.identity()));

            IncapacidadResponse dto = toResponse(e, empMap, puestoMap);

            return ResponseEntity.ok(dto);
        } catch (Exception ex) {
            log.error("Error al consultar incapacidad por ID: {}", ex.getMessage(), ex);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error al consultar la incapacidad."));
        }
    }



    @Transactional(readOnly = true)
    public ResponseEntity<?> listarFiltrado(Integer empleadoTitularId,
                                            Integer empleadoInterinoId,
                                            String claveCCT,
                                            Date desde,
                                            Date hasta,
                                            Boolean solapado) {
        try {
            List<IncapacidadesEntity> base;

            // Filtros
            if (empleadoTitularId == null && empleadoInterinoId == null && claveCCT == null && desde == null && hasta == null) {
                base = repo.findAll();
            } else if (empleadoTitularId != null) {
                base = repo.findAllByEmpleadoTitularId(empleadoTitularId.toString());
            } else if (empleadoInterinoId != null) {
                base = repo.findAllByEmpleadoInternoId(empleadoInterinoId.toString());
            } else if (claveCCT != null) {
                base = repo.findAllByClaveCCT(claveCCT);
            } else if (desde != null && hasta != null) {
                if (hasta.before(desde)) {
                    return ResponseEntity.badRequest().body(Map.of("error", "El campo 'hasta' no puede ser anterior a 'desde'."));
                }
                base = Boolean.TRUE.equals(solapado)
                        ? repo.findAllByDesdeLessThanEqualAndHastaGreaterThanEqual(hasta, desde)
                        : repo.findAllByDesdeBetween(desde, hasta);
            } else {
                return ResponseEntity.badRequest().body(Map.of("error", "Para filtrar por fechas, envía ambos: 'desde' y 'hasta'."));
            }

            if (base.isEmpty()) {
                return ResponseEntity.status(404).body(Map.of("mensaje", "Sin resultados."));
            }

            // ====== Enriquecimiento sin N+1 ======
            Set<Integer> empIds = new HashSet<>();
            Set<Integer> puestoIds = new HashSet<>();
            for (IncapacidadesEntity e : base) {
                if (e.getEmpleadoTitularId() != null) empIds.add(e.getEmpleadoTitularId());
                if (e.getEmpleadoInternoId() != null) empIds.add(e.getEmpleadoInternoId());
                if (e.getPuestoId() != null) puestoIds.add(e.getPuestoId());
                if (e.getPuestoInternoId() != null) puestoIds.add(e.getPuestoInternoId());
            }

            Map<Integer, EmpleadoEntity> empMap = empIds.isEmpty() ? Map.of()
                    : empleadoRepo.findAllById(empIds).stream()
                    .collect(Collectors.toMap(EmpleadoEntity::getIdNumeroEmpleado, Function.identity()));

            Map<Integer, PuestoEntity> puestoMap = puestoIds.isEmpty() ? Map.of()
                    : puestoRepo.findAllById(puestoIds).stream()
                    .collect(Collectors.toMap(PuestoEntity::getId, Function.identity()));

            List<IncapacidadResponse> out = base.stream()
                    .map(e -> toResponse(e, empMap, puestoMap))
                    .collect(Collectors.toList());

            return ResponseEntity.ok(out);

        } catch (Exception e) {
            log.error("Error en listarFiltrado: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error al listar incapacidades."));
        }
    }

    private String validar(IncapacidadesEntity e) {
        if (e.getDesde() == null) return "El campo 'desde' es obligatorio.";
        if (e.getHasta() == null) return "El campo 'hasta' es obligatorio.";
        if (e.getHasta().before(e.getDesde())) return "El campo 'hasta' no puede ser anterior a 'desde'.";
        if (e.getEmpleadoTitularId() != null && e.getEmpleadoTitularId() <= 0) return "empleadoTitularId debe ser positivo.";
        if (e.getPuestoId() != null && e.getPuestoId() <= 0) return "puestoId debe ser positivo.";
        if (e.getEmpleadoInternoId() != null && e.getEmpleadoInternoId() <= 0) return "empleadoInterinoId debe ser positivo.";
        if (e.getPuestoInternoId() != null && e.getPuestoInternoId() <= 0) return "puestoInternoId debe ser positivo.";
        return null;
    }

    private int calcularDias(Date desde, Date hasta) {
        long ms = hasta.getTime() - desde.getTime();
        return (int) (ms / (1000 * 60 * 60 * 24)) + 1;
    }

    private IncapacidadResponse toResponse(IncapacidadesEntity e,
                                           Map<Integer, EmpleadoEntity> empMap,
                                           Map<Integer, PuestoEntity> puestoMap) {
        IncapacidadResponse dto = new IncapacidadResponse();
        dto.setId(e.getId());
        dto.setClaveCCT(e.getClaveCCT());
        dto.setNumeroSerieIncapacidad(e.getNumeroSerieIncapacidad());
        dto.setDesde(e.getDesde());
        dto.setHasta(e.getHasta());
        dto.setDiasIncapacidad(e.getDiasIncapacidad());
        dto.setMotivo(e.getMotivo());
        dto.setEstatus(e.getStatus());
        dto.setPuesto(e.getPuesto());
        dto.setSueldoDiario(e.getSueldoDiario());

        dto.setEmpleadoTitularId(e.getEmpleadoTitularId());
        dto.setEmpleadoInterinoId(e.getEmpleadoInternoId());
        dto.setPuestoId(e.getPuestoId());
        dto.setPuestoInterinoId(e.getPuestoInternoId());
        

        // Empleados
        if (e.getEmpleadoTitularId() != null) {
            dto.setEmpleadoTitular(toEmpleadoDTO(empMap.get(e.getEmpleadoTitularId())));
        }
        if (e.getEmpleadoInternoId() != null) {
            dto.setEmpleadoInterino(toEmpleadoDTO(empMap.get(e.getEmpleadoInternoId())));
        }

        // Puestos (opcional)
        if (e.getPuestoId() != null) {
            dto.setPuestoTitular(toPuestoDTO(puestoMap.get(e.getPuestoId())));
        }
        if (e.getPuestoInternoId() != null) {
            dto.setPuestoInterino(toPuestoDTO(puestoMap.get(e.getPuestoInternoId())));
        }

        return dto;
    }

    private EmpleadoResumenDTO toEmpleadoDTO(EmpleadoEntity em) {
        if (em == null) return null;
        EmpleadoResumenDTO d = new EmpleadoResumenDTO();
        d.setId(em.getIdNumeroEmpleado());
        d.setNumeroEmpleado(em.getNumeroEmpleado());
        d.setTipoEmpleado(em.getTipoEmpleado());
        d.setCurp(em.getCURP());
        d.setNss(em.getNSS());
        d.setEmail(em.getEmail());
        d.setTelefono(em.getTelefono());
        d.setPersona(toPersonaDTO(em.getPersona()));
        d.setEstudios(em.getEstudios());
        return d;
    }

    private PersonaResumenDTO toPersonaDTO(PersonaEntity p) {
        if (p == null) return null;
        PersonaResumenDTO d = new PersonaResumenDTO();
        d.setIdPersona(p.getIdPersona());
        d.setRfc(p.getRfc());
        d.setNombre(p.getNombre());
        d.setPrimerApellido(p.getPrimerApellido());
        d.setSegundoApellido(p.getSegundoApellido());
        return d;
    }

    private PuestoResumenDTO toPuestoDTO(PuestoEntity pe) {
        if (pe == null) return null;
        PuestoResumenDTO d = new PuestoResumenDTO();
        d.setId(pe.getId());
        d.setNombre(pe.getNombre());
        return d;
    }

}
