package rh.api.sistema.configuracion.nomina_motor_calculo.mapper;

import org.mapstruct.Mapper;

import rh.api.sistema.configuracion.nomina_motor_calculo.domain.entity.NominaMotorConfigIsrEntity;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.NominaMotorConfigIsrDTO;

@Mapper(componentModel = "spring")
public interface NominaMotorConfigIsrMapper {
    NominaMotorConfigIsrDTO toDto(NominaMotorConfigIsrEntity entity);
    NominaMotorConfigIsrEntity toEntity(NominaMotorConfigIsrDTO dto);
}