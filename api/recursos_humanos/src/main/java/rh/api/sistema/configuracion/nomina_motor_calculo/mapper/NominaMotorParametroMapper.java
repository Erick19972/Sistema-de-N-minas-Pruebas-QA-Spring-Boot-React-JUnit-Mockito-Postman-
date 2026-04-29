package rh.api.sistema.configuracion.nomina_motor_calculo.mapper;

import org.mapstruct.Mapper;

import rh.api.sistema.configuracion.nomina_motor_calculo.domain.entity.NominatMotorParametroEntity;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.NominaMotorParametroDTO;


@Mapper(componentModel = "spring")
public interface NominaMotorParametroMapper {
        

    NominaMotorParametroDTO toDto(NominatMotorParametroEntity entity);

    NominatMotorParametroEntity toEntity(NominaMotorParametroDTO dto);

}
