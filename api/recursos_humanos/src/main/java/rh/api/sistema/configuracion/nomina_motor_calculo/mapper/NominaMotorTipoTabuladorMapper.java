package rh.api.sistema.configuracion.nomina_motor_calculo.mapper;



import org.mapstruct.Mapper;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.NominaMotorTipoTabuladorDTO;
import rh.core.persistence.model.NominaMotorTipoTabuladorEntity;

@Mapper(componentModel = "spring")
public interface NominaMotorTipoTabuladorMapper {
    NominaMotorTipoTabuladorDTO toDto(NominaMotorTipoTabuladorEntity entity);
    NominaMotorTipoTabuladorEntity toEntity(NominaMotorTipoTabuladorDTO dto);
}