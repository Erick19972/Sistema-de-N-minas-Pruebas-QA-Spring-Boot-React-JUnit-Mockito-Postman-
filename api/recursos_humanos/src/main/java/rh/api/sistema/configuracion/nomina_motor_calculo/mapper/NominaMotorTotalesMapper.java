package rh.api.sistema.configuracion.nomina_motor_calculo.mapper;

import java.util.Comparator;
import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import rh.api.sistema.configuracion.nomina_motor_calculo.domain.entity.NominaMotorTotalesConceptosEntity;
import rh.api.sistema.configuracion.nomina_motor_calculo.domain.entity.NominaMotorTotalesEntity;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.NominaMotorTotalesConceptosDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.NominaMotorTotalesDTO;

@Mapper(componentModel = "spring")
public interface NominaMotorTotalesMapper {

    NominaMotorTotalesDTO toDto(NominaMotorTotalesEntity entity);

    NominaMotorTotalesEntity toEntity(NominaMotorTotalesDTO dto);

    NominaMotorTotalesConceptosDTO conceptoToDto(NominaMotorTotalesConceptosEntity entity);

    @Mapping(target = "totalesNomina", ignore = true)
    NominaMotorTotalesConceptosEntity conceptoToEntity(NominaMotorTotalesConceptosDTO dto);


    default List<NominaMotorTotalesConceptosDTO> conceptosToDtos(List<NominaMotorTotalesConceptosEntity> entities) {
        return entities.stream()
                .map(this::conceptoToDto)
                .sorted(Comparator
                    .comparing(NominaMotorTotalesConceptosDTO::getTipoConcepto, Comparator.nullsLast(Comparator.naturalOrder()))
                    .thenComparing(NominaMotorTotalesConceptosDTO::getClaveEstatal, Comparator.nullsLast(String::compareTo)))
                .toList();
    }
    
}