package rh.api.sistema.configuracion.nomina_motor_calculo.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import rh.api.sistema.configuracion.nomina_motor_calculo.domain.entity.NominaMotorConceptoReglaEntity;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.NominaMotorConceptoReglaDTO;

@Mapper(componentModel = "spring")
public interface NominaMotorConceptoReglaMapper {


    NominaMotorConceptoReglaDTO toDto(NominaMotorConceptoReglaEntity entity);

    NominaMotorConceptoReglaEntity toEntity(NominaMotorConceptoReglaDTO dto);


    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromDto(NominaMotorConceptoReglaDTO dto, @MappingTarget NominaMotorConceptoReglaEntity entity);
}