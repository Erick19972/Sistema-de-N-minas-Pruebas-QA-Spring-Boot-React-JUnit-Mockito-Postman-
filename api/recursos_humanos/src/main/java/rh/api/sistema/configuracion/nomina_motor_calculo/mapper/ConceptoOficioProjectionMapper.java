package rh.api.sistema.configuracion.nomina_motor_calculo.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import rh.api.sistema.configuracion.nomina_motor_calculo.dto.ConceptoDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.model.NominaEmpleadoInfoProjection;

@Mapper(componentModel = "spring", uses = {TipoMapperHelper.class})
public interface ConceptoOficioProjectionMapper {

    ConceptoOficioProjectionMapper INSTANCE = Mappers.getMapper(ConceptoOficioProjectionMapper.class);

    @Mapping(target = "tipoCalculo", expression = "java(TipoMapperHelper.mapTipoCalculo(projection.getTipoCalculo()))")
    @Mapping(target = "tipoRegla", expression = "java(TipoMapperHelper.mapTipoFormula(projection.getTipoRegla()))")
    @Mapping(target = "tipo", expression = "java(TipoMapperHelper.mapTipoConceptoPercepcion(projection.getTipo()))")
    @Mapping(target = "tipoConcepto", expression = "java(TipoMapperHelper.mapTipoConcepto(projection.getTipoConcepto()))")
    @Mapping(target = "isssteZac",source = "isstezac")
    @Mapping(target = "tipoReferenciaEconomicaExenta", expression = "java(TipoMapperHelper.mapTipoReferenciaEconomica(projection.getTipoReferenciaEconomicaExenta()))")
    @Mapping(target = "desdeTabulador", constant = "false")
    @Mapping(target = "isrPersonalizado",source = "isrPersonalizado")
    @Mapping(target = "tipoReglaIsrPersonalizado", expression = "java(TipoMapperHelper.mapTipoFormula(projection.getTipoReglaIsrPersonalizado()))")
    @Mapping(target = "contenidoReglaIsrPersonalizado",source = "contenidoReglaIsrPersonalizado")
    ConceptoDTO toDto(NominaEmpleadoInfoProjection projection);

}
