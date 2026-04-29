package rh.api.sistema.configuracion.nomina_motor_calculo.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import rh.api.sistema.configuracion.nomina_motor_calculo.dto.ConceptoDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.model.NominaConceptoReglaProjection;

@Mapper(componentModel = "spring", uses = {TipoMapperHelper.class})
public interface ConceptoReglaProjectionMapper {

    ConceptoReglaProjectionMapper INSTANCE = Mappers.getMapper(ConceptoReglaProjectionMapper.class);

    @Mapping(target = "tipoCalculo", expression = "java(TipoCalculo.DESCONOCIDO)")
    @Mapping(target = "tipoRegla", expression = "java(TipoMapperHelper.mapTipoFormula(projection.getTipoRegla()))")
    @Mapping(target = "tipo", expression = "java(TipoMapperHelper.mapTipoConceptoPercepcion(projection.getTipo()))")
    @Mapping(target = "tipoConcepto", expression = "java(TipoMapperHelper.mapTipoConcepto(projection.getTipoConcepto()))")
    @Mapping(target = "isssteZac",source = "isstezac")
    @Mapping(target = "monto", expression = "java(java.math.BigDecimal.ZERO)")
    @Mapping(target = "tipoReferenciaEconomicaExenta", expression = "java(TipoMapperHelper.mapTipoReferenciaEconomica(projection.getTipoReferenciaEconomicaExenta()))")
    @Mapping(target = "desde", constant = "999999")
    @Mapping(target = "hasta", constant = "999999")
    @Mapping(target = "desdeTabulador", constant = "false")
    @Mapping(target = "isrPersonalizado",source = "isrPersonalizado")
    @Mapping(target = "tipoReglaIsrPersonalizado", expression = "java(TipoMapperHelper.mapTipoFormula(projection.getTipoReglaIsrPersonalizado()))")
    @Mapping(target = "contenidoReglaIsrPersonalizado",source = "contenidoReglaIsrPersonalizado")
    ConceptoDTO toDto(NominaConceptoReglaProjection projection);

}
