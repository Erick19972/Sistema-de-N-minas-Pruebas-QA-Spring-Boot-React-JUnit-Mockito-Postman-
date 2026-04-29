package rh.api.sistema.configuracion.nomina_motor_calculo.mapper;

import org.mapstruct.Mapper;

import rh.api.sistema.configuracion.nomina_motor_calculo.domain.entity.NominaMotorJobStatusEntity;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.NominaMotorJobStatusDTO;



@Mapper(componentModel = "spring")
public interface NominaMotorJobStatusMapper {
    
    NominaMotorJobStatusDTO toDto(NominaMotorJobStatusEntity entity);

    NominaMotorJobStatusEntity toEntity(NominaMotorJobStatusDTO dto);
}
