package rh.api.sistema.configuracion.personas;

import org.mapstruct.Mapper;


import rh.core.persistence.model.PersonaEntity;

/**
 * Mapper para convertir entidades {@link PersonaEntity} a objetos de transferencia de datos
 * {@link PersonaDTO}. Utiliza MapStruct con el modelo de componente de Spring para generar
 * automáticamente la implementación en tiempo de compilación.
 */
@Mapper(componentModel = "spring")
public interface PersonaMapper {

    /**
     * Convierte una instancia de {@link PersonaEntity} a su correspondiente {@link PersonaDTO}.
     * <p>
     * Esta operación copia los campos de la entidad a los atributos del DTO utilizando la
     * configuración predeterminada de MapStruct. Se asume que los nombres de propiedades en
     * {@code PersonaEntity} y {@code PersonaDTO} coinciden o están mapeados explícitamente en
     * otro lugar.
     * </p>
     *
     * @param entity instancia de {@link PersonaEntity} que se desea transformar; no debe ser {@code null}.
     * @return un nuevo objeto {@link PersonaDTO} cuyos valores se han copiado desde la entidad.
     */
    PersonaDTO toDto(PersonaEntity entity);
}
