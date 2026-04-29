package rh.api.sistema.configuracion.nomina_motor_calculo.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.PlazaEmpleadoPuestoDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.mapper.PlazaEmpleadoPuestoMapper;
import rh.api.sistema.configuracion.nomina_motor_calculo.model.PlazaEmpleadoPuestoConceptoProjection;
import rh.api.sistema.configuracion.nomina_motor_calculo.repository.NominaMotorPercepcionRepository;


@Service
@RequiredArgsConstructor
public class NominaMotorPlazaEmpleadoService {
    
    private final NominaMotorPercepcionRepository nominaMotorPercepcionRepository;

    public List<PlazaEmpleadoPuestoDTO> getPlazaPuestoByEmpleadoIdAndPlazaId(Integer quincena, Long empleadoId, Long plazaId,BigDecimal porcentajeDefaultIsssteZac ) {
        List<PlazaEmpleadoPuestoConceptoProjection> projections =
                nominaMotorPercepcionRepository.getPlazaPuestoByEmpleadoIdAndPlazaId(empleadoId, plazaId, porcentajeDefaultIsssteZac,quincena);

        return projections.stream()
                .map(PlazaEmpleadoPuestoMapper.INSTANCE::toDto)
                .toList();
    }
}
