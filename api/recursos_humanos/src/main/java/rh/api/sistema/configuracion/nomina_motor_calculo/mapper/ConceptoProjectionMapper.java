package rh.api.sistema.configuracion.nomina_motor_calculo.mapper;


import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import rh.api.sistema.configuracion.nomina_concepto_percepciones.interfaces.PercepcionesTabuladorBaseConPlanProjection;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.ConceptoDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.model.PercepcionesTabularesProjection;

/**
 * Mapper para convertir instancias de {@link PercepcionesTabuladorBaseConPlanProjection}
 * a objetos {@link ConceptoDTO}.
 * <p>
 * Utiliza MapStruct para generar automáticamente la implementación en tiempo de compilación.
 * </p>
 */
@Mapper(componentModel = "spring", uses = {TipoMapperHelper.class})
public interface ConceptoProjectionMapper {

    ConceptoProjectionMapper INSTANCE = Mappers.getMapper(ConceptoProjectionMapper.class);

    /**
     * Convierte una proyección {@link PercepcionesTabuladorBaseConPlanProjection} a
     * un {@link ConceptoDTO}.
     * <p>
     * La propiedad {@code tabular} se define siempre como <code>true</code>.
     * </p>
     *
     * @param projection instancia de {@link PercepcionesTabuladorBaseConPlanProjection}
     *                   que contiene los datos de la proyección.
     * @return un nuevo objeto {@link ConceptoDTO} con los campos mapeados desde la proyección
     *         y <code>tabular</code> establecido en <code>true</code>.
     */
    @Mapping(target = "tipo", expression = "java(TipoConceptoPercepcion.TABULAR)")
    @Mapping(target = "tipoConcepto", expression = "java(TipoConcepto.PERCEPCION)")
    @Mapping(target = "tipoCalculo", expression = "java(TipoCalculo.DESCONOCIDO)")
    @Mapping(target = "tipoRegla", expression = "java(TipoRegla.DESCONOCIDO)")
    @Mapping(target = "contenidoRegla", ignore = true)
    @Mapping(target = "isssteZac",source = "isstezac")
    @Mapping(target = "tipoReferenciaEconomicaExenta", expression = "java(TipoMapperHelper.mapTipoReferenciaEconomica(projection.getTipoReferenciaEconomicaExenta()))")
    @Mapping(target = "desde", constant = "999999")
    @Mapping(target = "hasta", constant = "999999")
    @Mapping(target = "desdeTabulador", constant = "true")
    @Mapping(target = "isrPersonalizado",source = "isrPersonalizado")
    @Mapping(target = "contenidoReglaIsrPersonalizado", ignore = true)
    @Mapping(target = "tipoReglaIsrPersonalizado", expression = "java(TipoRegla.DESCONOCIDO)")
    ConceptoDTO toDto(PercepcionesTabularesProjection projection);
}