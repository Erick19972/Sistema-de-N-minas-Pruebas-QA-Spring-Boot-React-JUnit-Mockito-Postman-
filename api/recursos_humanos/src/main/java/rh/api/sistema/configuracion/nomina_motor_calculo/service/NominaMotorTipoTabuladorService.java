package rh.api.sistema.configuracion.nomina_motor_calculo.service;

import org.springframework.stereotype.Service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.NominaMotorTipoTabuladorDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.mapper.NominaMotorTipoTabuladorMapper;
import rh.core.persistence.repository.NominaMotorTipoTabuladorRepository;

@Service
@RequiredArgsConstructor
public class NominaMotorTipoTabuladorService {

    private final NominaMotorTipoTabuladorRepository repository;
    private final NominaMotorTipoTabuladorMapper mapper;

    public NominaMotorTipoTabuladorDTO obtenerPorId(Long id) {
        return repository.findById(Math.toIntExact(id))
                .map(mapper::toDto)
                .orElseThrow(() -> new EntityNotFoundException("No se encontró el tabulador con id=" + id));
    }
}
