package rh.api.sistema.configuracion.nomina_motor_calculo.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import rh.api.sistema.configuracion.nomina_motor_calculo.dto.PlazaEmpleadoPuestoDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.model.PlazaEmpleadoPuestoConceptoProjection;

@Mapper(componentModel = "spring", uses = {TipoMapperHelper.class})
public interface PlazaEmpleadoPuestoMapper {

    PlazaEmpleadoPuestoMapper INSTANCE = Mappers.getMapper(PlazaEmpleadoPuestoMapper.class);

    @Mapping(target = "tipoEmpleadoPlaza", expression = "java(TipoMapperHelper.mapTipoEmpleadoPlaza(entity.getTipoEmpleadoPlaza()))")
    PlazaEmpleadoPuestoDTO toDto(PlazaEmpleadoPuestoConceptoProjection entity);
}
