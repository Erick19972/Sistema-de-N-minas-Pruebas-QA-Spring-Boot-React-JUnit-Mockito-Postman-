package rh.api.sistema.configuracion.nomina_motor_calculo.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import rh.api.sistema.configuracion.nomina_motor_calculo.dto.ConceptoDTO;

@Mapper(componentModel = "spring")
public interface ConceptoMapper {

    ConceptoMapper INSTANCE = Mappers.getMapper(ConceptoMapper.class);

    ConceptoDTO clone(ConceptoDTO original);
}