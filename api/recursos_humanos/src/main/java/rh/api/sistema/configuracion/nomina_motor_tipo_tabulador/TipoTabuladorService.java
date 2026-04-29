package rh.api.sistema.configuracion.nomina_motor_tipo_tabulador;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import rh.api.sistema.configuracion.nomina_motor_utilerias.dtos.TipoTabuladorRequest;
import rh.core.persistence.model.NominaMotorTabuladorBaseConPlan;
import rh.core.persistence.model.NominaMotorTipoTabuladorEntity;
import rh.core.persistence.model.TipoTabuladorEntity;
import rh.core.persistence.repository.NominaMotorTabuladorConPlanRepository;
import rh.core.persistence.repository.NominaMotorTipoTabuladorRepository;
import rh.core.persistence.repository.TipoTabuladorRepositoryD;

@Service
@RequiredArgsConstructor
public class TipoTabuladorService {
    private final TipoTabuladorRepositoryD repository;

    @Autowired
    private NominaMotorTipoTabuladorRepository nominaMotorTipoTabuladorRepository;

    @Autowired
    private NominaMotorTabuladorConPlanRepository tabuladorRepository;

    public List<TipoTabuladorEntity> getAll() {
        return repository.findAll();
    }

    public Optional<TipoTabuladorEntity> getById(Long id) {
        return repository.findById(id);
    }

    public Optional<TipoTabuladorEntity> getByNombreIgnoreCase(String nombre) {
        return repository.findByNombreIgnoreCase(nombre);
    }

     public NominaMotorTipoTabuladorEntity actualizarTipoTabulador(Integer id, TipoTabuladorRequestDos request) {
        NominaMotorTipoTabuladorEntity entidadExistente = nominaMotorTipoTabuladorRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("No se encontró un TipoTabulador con el ID: " + id));

        entidadExistente.setNombre(request.getNombre());
        entidadExistente.setDescripcion(request.getDescripcion());
        entidadExistente.setDesde(request.getDesde());
        entidadExistente.setHasta(request.getHasta());
        entidadExistente.setIsActivo(request.getIsActivo());
        return nominaMotorTipoTabuladorRepository.save(entidadExistente);
    }

    /**
     * Crea y guarda un nuevo tipo de tabulador.
     */
    public NominaMotorTipoTabuladorEntity crearTipoTabulador(TipoTabuladorRequestDos req) {
        NominaMotorTipoTabuladorEntity ent = new NominaMotorTipoTabuladorEntity();
        ent.setTipoId(req.getTipoId());
        ent.setNombre(req.getNombre());
        ent.setDesde(req.getDesde()); // INTEGER tal cual
        ent.setHasta(req.getHasta()); // INTEGER tal cual
        ent.setIsActivo(req.getIsActivo());
        ent.setDescripcion(req.getDescripcion());
        ent.setFechaCarga(LocalDateTime.now());
        ent.setUsuarioIdCreacion(req.getUsuarioIdCreacion()); // 👈 aquí
        return nominaMotorTipoTabuladorRepository.save(ent);
    }

    private Integer toYyyyMMdd(LocalDate d) {
        if (d == null)
            return null;
        return d.getYear() * 10000 + d.getMonthValue() * 100 + d.getDayOfMonth();
    }

    public List<NominaMotorTipoTabuladorEntity> listarTiposTabulador() {
        return nominaMotorTipoTabuladorRepository.findAll();
    }

    /**
     * Obtiene todas las filas de tabulador para un tipo de nómina
     * y los datos de ese tipo.
     */
    public Map<String, Object> obtenerPorTipoNomina(Integer tipoNominaId) {
        // 1) Recuperar el tipo de nómina
        NominaMotorTipoTabuladorEntity tipo = nominaMotorTipoTabuladorRepository.findById(tipoNominaId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Tipo de nómina no encontrado con id " + tipoNominaId));

        // 2) Recuperar los detalles de tabulador
        List<NominaMotorTabuladorBaseConPlan> detalles = tabuladorRepository.findByTipoNominaId(tipoNominaId);

        return Map.of(
                "tipoNomina", tipo,
                "detalles", detalles);
    }



  /** Lista filtrada por texto: Plan | Sin Plan | Interino (o 1|2|3). */
    public List<NominaMotorTipoTabuladorEntity> listarFiltrados(String tipo) {
        Integer tipoId = toTipoId(tipo); // null => sin filtro
        return (tipoId == null) ? nominaMotorTipoTabuladorRepository.findAll() : nominaMotorTipoTabuladorRepository.findByTipoId(tipoId);
    }

    // --- mapping texto -> id (1/2/3) ---
    private Integer toTipoId(String raw) {
        if (raw == null || raw.isBlank()) return null;
        String k = java.text.Normalizer.normalize(raw, java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").trim().toLowerCase();

        if (k.matches("\\d+")) { // acepta "1","2","3"
            int v = Integer.parseInt(k);
            return (v >= 1 && v <= 3) ? v : null;
        }
        return switch (k) {
            case "plan", "con plan", "con_plan" -> 1;   // "Plan" del select cae aquí
            case "sin plan", "sin_plan"         -> 2;
            case "interino", "interinos"        -> 3;
            default -> null; // sin filtro si llega algo no reconocido
        };
    }



}
