package rh.api.sistema.configuracion.nomina_motor_calculo.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import rh.api.sistema.configuracion.nomina_motor_calculo.domain.entity.NominaMotorPercepcionEntity;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.NominaMotorPercepcionDTO;

/**
 * Mapper para convertir entre {@link NominaMotorPercepcionEntity} (entidad) y {@link NominaMotorPercepcionDTO} (DTO).
 * <p>
 * Utiliza MapStruct para generar implementaciones en tiempo de compilación. Configurado con {@code componentModel="spring"}
 * para que la implementación resultante pueda inyectarse como bean de Spring.
 * </p>
 */
@Mapper(componentModel = "spring")
public interface NominaMotorPercepcionMapper {
    
    /**
     * Convierte una entidad {@link NominaMotorPercepcionEntity} a su objeto de transferencia {@link NominaMotorPercepcionDTO}.
     *
     * @param entity entidad de tipo {@code NominaMotorPercepcion} que se desea mapear.
     * @return DTO equivalente con los mismos valores de propiedad que la entidad de entrada.
     */
    NominaMotorPercepcionDTO toDto(NominaMotorPercepcionEntity entity);

   /**
     * Convierte un objeto de transferencia {@link NominaMotorPercepcionDTO} a su entidad correspondiente {@link NominaMotorPercepcionEntity}.
     *
     * @param dto DTO de tipo {@code NominaMotorPercepcionDTO} que se desea mapear.
     * @return Entidad equivalente con los mismos valores de propiedad que el DTO de entrada.
     */
    NominaMotorPercepcionEntity toEntity(NominaMotorPercepcionDTO dto);

    /**
     * Copia (actualiza) los valores no nulos de un {@link NominaMotorPercepcionDTO} en una entidad {@link NominaMotorPercepcionEntity} existente.
     * <p>
     * Usado principalmente para operaciones de tipo "patch" o "partial update", donde solo algunos campos del DTO deben sobrescribir
     * los de la entidad, ignorando aquellos campos que vienen como {@code null} en el DTO. El resto de las propiedades de la entidad
     * original permanece sin cambios.
     * </p>
     *
     * @param dto    Objeto de transferencia {@code NominaMotorPercepcionDTO} cuyos valores se desean copiar.
     *               Las propiedades con valor {@code null} no reemplazarán el valor existente en la entidad.
     * @param entity Entidad {@code NominaMotorPercepcion} que será actualizada con los valores del DTO.
     */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromDto(NominaMotorPercepcionDTO dto, @MappingTarget NominaMotorPercepcionEntity entity);
}