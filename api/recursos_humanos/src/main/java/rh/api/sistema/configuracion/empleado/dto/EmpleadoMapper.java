package rh.api.sistema.configuracion.empleado.dto;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import rh.core.persistence.model.EmpleadoEntity;

/**
 * Mapper para convertir entidades {@link EmpleadoEntity} a objetos de transferencia de datos
 * {@link EmpleadoDTO}. Utiliza MapStruct con el modelo de componente de Spring para generar
 * automáticamente la implementación en tiempo de compilación.
 */
@Mapper(componentModel = "spring")
public interface EmpleadoMapper {

    /**
     * Convierte una instancia de {@link EmpleadoEntity} a su correspondiente {@link EmpleadoDTO}.
     * <p>
     * Este método utiliza MapStruct para copiar automáticamente los campos de la entidad al DTO.
     * Además, se definen mapeos explícitos para las propiedades:
     * <ul>
     *   <li><b>CURP</b> → {@code curp}</li>
     *   <li><b>NSS</b>  → {@code nss}</li>
     * </ul>
     * Gracias a estas anotaciones, MapStruct invocará el getter {@code getCURP()} de la entidad
     * para poblar {@code setCurp(...)} en el DTO, y lo mismo para {@code NSS}.
     * </p>
     *
     * @param entity instancia de {@link EmpleadoEntity} que se desea transformar;
     *               no debe ser {@code null}.
     * @return un nuevo objeto {@link EmpleadoDTO} cuyos valores se han copiado desde la entidad,
     *         incluyendo <code>curp</code> y <code>nss</code>.
     * @throws NullPointerException si {@code entity} es {@code null}.
     */
    @Mapping(source = "CURP", target = "curp")
    @Mapping(source = "NSS",  target = "nss")
    EmpleadoDTO toDto(EmpleadoEntity entity);
}
