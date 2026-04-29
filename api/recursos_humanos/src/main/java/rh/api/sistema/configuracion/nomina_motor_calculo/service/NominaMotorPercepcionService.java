package rh.api.sistema.configuracion.nomina_motor_calculo.service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.ConceptoDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.mapper.ConceptoOficioProjectionMapper;
import rh.api.sistema.configuracion.nomina_motor_calculo.mapper.ConceptoProjectionMapper;
import rh.api.sistema.configuracion.nomina_motor_calculo.mapper.ConceptoReglaProjectionMapper;
import rh.api.sistema.configuracion.nomina_motor_calculo.mapper.NominaMotorPercepcionMapper;
import rh.api.sistema.configuracion.nomina_motor_calculo.model.PercepcionesTabularesProjection;
import rh.api.sistema.configuracion.nomina_motor_calculo.repository.NominaMotorPercepcionRepository;
/**
 * Servicio que maneja las operaciones CRUD para las entidades de percepción del motor de nómina.
 * <p>
 * Este servicio delega en {@link NominaMotorPercepcionRepository} para la persistencia y en
 * {@link NominaMotorPercepcionMapper} para convertir entre entidad y DTO.
 * </p>
 */
@Service
@Transactional
@RequiredArgsConstructor
public class NominaMotorPercepcionService {
    
    private final NominaMotorPercepcionRepository nominaMotorPercepcionRepository;
 

    public List<ConceptoDTO> findConceptosByEmpleadoId(Long idEmpleado,Integer quincena) {
        return nominaMotorPercepcionRepository.findInfoByEmpleadoId(idEmpleado,quincena)
                        .stream()
                        .map(ConceptoOficioProjectionMapper.INSTANCE::toDto)
                        .collect(Collectors.toCollection(ArrayList::new));
    }

      /**
     * Obtiene las percepciones tabulares filtradas por los parámetros especificados.
     *
     * @param idCategoria ID de la categoría (opcional).
     * @param idClaveFed ID de la clave federal (opcional).
     * @param idPuesto ID del puesto (opcional).
     * @param tiposConcepto Lista de tipos de concepto (opcional).
     * @param tipoTabulador Tipo de tabulador (opcional).
     * @return Lista de percepciones tabulares que coincidan con los filtros.
     */
    public List<ConceptoDTO> retrieveConceptosByTabulatorFilter(
            Long idCategoria,
            Long idClaveFed,
            Long idPuesto,
            Integer tipoTabulador,
            Integer quincena,
            Long idTabulador) {

        List<PercepcionesTabularesProjection> percepciones = nominaMotorPercepcionRepository.listarPercepcionesPorFiltro(
                idCategoria,
                idClaveFed,
                idPuesto,
                tipoTabulador,
                idTabulador
        );

         return percepciones.stream()
                .map(percepcion -> {
                    ConceptoDTO dto = ConceptoProjectionMapper.INSTANCE.toDto(percepcion);
                    dto.setDesde(quincena);
                    dto.setHasta(quincena);
                    return dto;
                })
                .toList();
    }


    public List<ConceptoDTO> findAllWithRegla(Integer quincena) {
        return nominaMotorPercepcionRepository.findAllWithRegla()
                .stream()
                .map(percepcion -> {
                    ConceptoDTO dto = ConceptoReglaProjectionMapper.INSTANCE.toDto(percepcion);
                    dto.setDesde(quincena);
                    dto.setHasta(quincena);
                    return dto;
                })
                .toList();
    }

}
