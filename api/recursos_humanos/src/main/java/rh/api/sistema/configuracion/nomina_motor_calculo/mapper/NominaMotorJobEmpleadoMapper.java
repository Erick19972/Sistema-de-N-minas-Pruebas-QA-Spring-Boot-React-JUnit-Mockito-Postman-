package rh.api.sistema.configuracion.nomina_motor_calculo.mapper;

import java.util.List;

import org.mapstruct.Mapper;

import rh.api.sistema.configuracion.nomina_motor_calculo.domain.entity.NominaMotorJobEmpleadoEntity;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.EmpleadoNominaDTO;

@Mapper(componentModel = "spring")
public interface NominaMotorJobEmpleadoMapper {

    // Entity → DTO
    EmpleadoNominaDTO toDto(NominaMotorJobEmpleadoEntity entity);

    // DTO → Entity
    NominaMotorJobEmpleadoEntity toEntity(EmpleadoNominaDTO dto);

    // List<Entity> → List<DTO>
    List<EmpleadoNominaDTO> toDtoList(List<NominaMotorJobEmpleadoEntity> entities);

    // List<DTO> → List<Entity>
    List<NominaMotorJobEmpleadoEntity> toEntityList(List<EmpleadoNominaDTO> dtos);
}