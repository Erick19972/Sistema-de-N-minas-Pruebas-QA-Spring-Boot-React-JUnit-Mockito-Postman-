package rh.api.sistema.configuracion.nomina_tipos_nomina;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import rh.core.persistence.model.MotorNominaPercepcionEntity;
import rh.core.persistence.model.TipoNominaConceptoEntity;
import rh.core.persistence.model.TipoNominaEntity;
import rh.core.persistence.repository.NominaMotorPerceptionRepository;
import rh.core.persistence.repository.TipoNominaConceptoRepository;
import rh.core.persistence.repository.TipoNominaRepository;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;

@Service
public class TipoNominaAdminService {

    @Autowired
    private TipoNominaRepository tipoNominaRepository;

    @Autowired
    private TipoNominaConceptoRepository tipoNominaConceptoRepository;

    @Autowired
    private NominaMotorPerceptionRepository percepcionRepository;

    // Guarda el tipo de nómina
    public TipoNominaEntity guardarTipoNomina(TipoNominaEntity tipoNomina) {
        return tipoNominaRepository.save(tipoNomina);
    }

    // Guarda los conceptos asociados a un tipo de nómina
    // Guarda los conceptos asociados a un tipo de nómina y retorna la lista de
    // entidades guardadas
    public List<TipoNominaConceptoEntity> guardarConceptosPorTipoNomina(TipoNominaConceptosDTO dto) {

        // Busca el tipo de nómina por ID usando el repositorio; si no lo encuentra,
        // lanza una excepción
        TipoNominaEntity tipoNomina = tipoNominaRepository.findById(dto.getTipoNominaId().intValue())
                .orElseThrow(() -> new RuntimeException("Tipo de nómina no encontrado"));

        // Crea una lista para almacenar las entidades que serán guardadas
        List<TipoNominaConceptoEntity> conceptosGuardados = new ArrayList<>();

        // Recorre la lista de IDs de percepciones que vienen desde el DTO
        for (Integer percepcionId : dto.getPercepcionIds()) {

            // Busca la percepción por su ID; si no la encuentra, lanza una excepción
            MotorNominaPercepcionEntity percepcion = percepcionRepository.findById(percepcionId.longValue())
                    .orElseThrow(() -> new RuntimeException("Percepción no encontrada"));

            // Crea una nueva instancia de la entidad que representa la relación tipo_nómina
            // <-> percepción
            TipoNominaConceptoEntity entidad = new TipoNominaConceptoEntity();

            // Asigna el tipo de nómina a la entidad
            entidad.setTipoNomina(tipoNomina);

            // Asigna la percepción a la entidad
            entidad.setPercepcionId(percepcion);

            // Guarda la entidad en la base de datos
            TipoNominaConceptoEntity guardado = tipoNominaConceptoRepository.save(entidad);

            // Agrega la entidad guardada a la lista
            conceptosGuardados.add(guardado);
        }

        // Retorna la lista de entidades que fueron guardadas exitosamente
        return conceptosGuardados;
    }

    public List<TipoNominaEntity> obtenerTodosLosTiposNomina() {
        return tipoNominaRepository.findAll();
    }

    // Método que obtiene los detalles de un tipo de nómina por su ID, incluyendo
    // los conceptos asociados
    public List<TipoNominaConceptoEntity> obtenerDetallePorId(Long id) {

        // Busca el tipo de nómina por ID. Si no lo encuentra, lanza una excepción
        // TipoNominaEntity tipoNomina = tipoNominaRepository.findById(id)
        // .orElseThrow(() -> new RuntimeException("Tipo de nómina no encontrado"));

        // Obtiene la lista de conceptos asociados al tipo de nómina usando su ID
        List<TipoNominaConceptoEntity> conceptos = tipoNominaConceptoRepository.findByTipoNomina_Id(id);

        // Crea un nuevo DTO para encapsular los datos
        // TipoNominaConceptosDTO dto = new TipoNominaConceptosDTO();

        // Asigna el objeto TipoNominaEntity al DTO
        // dto.setTipoNomina(tipoNomina);

        // Asigna la lista de conceptos relacionados al DTO
        // dto.setConceptos(conceptos);

        // Retorna el DTO completo con el tipo de nómina y sus conceptos
        return conceptos;
    }

    @Transactional
    public TipoNominaEntity actualizarTipoNominaYPercepciones(TipoNominaConceptosDTO dto) {
        Integer tipoNominaId = dto.getTipoNomina().getId();

        // 1. Buscar TipoNomina existente
        TipoNominaEntity existente = tipoNominaRepository.findById(tipoNominaId)
                .orElseThrow(() -> new RuntimeException("Tipo de nómina no encontrado"));

        // 2. Actualizar campos
        existente.setTipoNomina(dto.getTipoNomina().getTipoNomina());
        existente.setTipo(dto.getTipoNomina().getTipo());
        existente.setDescripcion(dto.getTipoNomina().getDescripcion());
        existente.setHabilitado(dto.getTipoNomina().getHabilitado());
        existente.setTomarIncidencias(dto.getTipoNomina().getTomarIncidencias());
        existente.setTomarTodosConceptos(dto.getTipoNomina().getTomarTodosConceptos());
        existente.setSeleccionarConceptos(dto.getTipoNomina().getSeleccionarConceptos());

        // 3. Guardar cambios en TipoNomina
        tipoNominaRepository.save(existente);

        // 4. Eliminar percepciones existentes para este TipoNomina
        tipoNominaConceptoRepository.deleteByTipoNomina_Id(tipoNominaId);

        // 5. Insertar nuevas percepciones (asociaciones)
        for (Integer percepcionId : dto.getPercepcionIds()) {
            TipoNominaConceptoEntity nuevo = new TipoNominaConceptoEntity();
            nuevo.setTipoNomina(existente);

            MotorNominaPercepcionEntity percepcion = percepcionRepository
                    .findById(Long.valueOf(percepcionId))
                    .orElseThrow(() -> new RuntimeException("Percepción no encontrada con ID: " + percepcionId));

            nuevo.setPercepcionId(percepcion); // Este método espera un objeto, no un ID
            tipoNominaConceptoRepository.save(nuevo);
        }

        return existente;
    }

    @Transactional
    public void eliminarTipoNominaConPercepciones(Integer tipoNominaId) {
        // Verificamos que el tipoNomina exista
        tipoNominaRepository.findById(tipoNominaId)
                .orElseThrow(() -> new RuntimeException("Tipo de nómina no encontrado con ID: " + tipoNominaId));

        // Eliminamos las percepciones asociadas (relaciones en tipo_nomina_conceptos)
        tipoNominaConceptoRepository.deleteByTipoNomina_Id(tipoNominaId);

        // Luego eliminamos el TipoNomina
        tipoNominaRepository.deleteById(tipoNominaId);
    }

}