package rh.api.sistema.configuracion.nomina_motor_calculo.service;

import lombok.RequiredArgsConstructor;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoTablaIsr;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.NominaMotorConfigIsrDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.mapper.NominaMotorConfigIsrMapper;
import rh.api.sistema.configuracion.nomina_motor_calculo.repository.NominaMotorConfigIsrRepository;

import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Servicio para el cálculo del ISR utilizando la configuración de tramos ISR almacenados en base de datos.
 * Proporciona métodos para obtener la tabla de ISR configurada y para calcular el ISR correspondiente
 * a un ingreso específico.
 */
@Service
@RequiredArgsConstructor
public class NominaMotorConfigIsrService {



    /**
     * Repositorio para consultar la configuración de tramos ISR desde la base de datos.
     */
    private final NominaMotorConfigIsrRepository repository;

    /**
     * Mapper para convertir entidades de tramos ISR a sus DTO correspondientes.
     */
    private final NominaMotorConfigIsrMapper mapper;

    /**
     * Obtiene la tabla de ISR configurada para un año fiscal y periodicidad determinada,
     * retornando una lista de DTOs con los tramos correspondientes.
     *
     * @param anio Año fiscal para el cual se requiere la tabla ISR.
     * @param periodicidad Tipo de tabla ISR (quincenal, mensual, anual).
     * @return Lista de {@link NominaMotorConfigIsrDTO} con los tramos configurados para el año y periodicidad especificados.
     */
    public List<NominaMotorConfigIsrDTO> getIsrTableForCalculation(Integer anio, TipoTablaIsr periodicidad) {
        return repository
                .findByAnioFiscalAndTipoTablaIsr( anio, periodicidad)
                .stream()
                .map(mapper::toDto)
                .toList();
    }


}
