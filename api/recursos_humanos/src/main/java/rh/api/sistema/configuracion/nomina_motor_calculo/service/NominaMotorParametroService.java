package rh.api.sistema.configuracion.nomina_motor_calculo.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import rh.api.sistema.configuracion.nomina_motor_calculo.domain.entity.NominatMotorParametroEntity;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.NominaMotorParametroDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.mapper.NominaMotorParametroMapper;
import rh.api.sistema.configuracion.nomina_motor_calculo.repository.NominatMotorParametroRepository;
@Service
@RequiredArgsConstructor
public class NominaMotorParametroService {

     private final NominatMotorParametroRepository parametroRepository;
     private final NominaMotorParametroMapper nominaMotorParametroMapper;


    public List<NominaMotorParametroDTO> findAll() {
        return parametroRepository.findAll().stream()
                .map(nominaMotorParametroMapper::toDto)
                .toList()
                ;
    }

    public List<NominaMotorParametroDTO> findByQuincena(Integer quincena) {
        if (quincena == null) {
            throw new IllegalArgumentException("Quincena no puede ser nulo");
        }
        return parametroRepository
            .findByQuincena(quincena)
            .stream()
            .map(nominaMotorParametroMapper::toDto)
            .toList()
        ;
    }

    public NominaMotorParametroDTO findById(Long id) {
        return parametroRepository.findById(id)
                .map(nominaMotorParametroMapper::toDto)
                .orElseThrow(() -> new RuntimeException("No se encontró el parámetro"));
    }

    public NominaMotorParametroDTO findByClave(String clave) {
        return parametroRepository.findByClave(clave)
                .map(nominaMotorParametroMapper::toDto)
                .orElseThrow(() -> new RuntimeException("No se encontró el parámetro con clave: " + clave));
    }

    public NominaMotorParametroDTO save(NominaMotorParametroDTO dto) {
        NominatMotorParametroEntity entity = nominaMotorParametroMapper.toEntity(dto);
        return nominaMotorParametroMapper.toDto(parametroRepository.save(entity));
    }

    
    public void delete(Long id) {
        parametroRepository.deleteById(id);
    }

}
