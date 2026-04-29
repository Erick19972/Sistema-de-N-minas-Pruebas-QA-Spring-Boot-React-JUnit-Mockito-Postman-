package rh.api.sistema.configuracion.fup;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import rh.api.sistema.configuracion.fup.interfaces.ClaveFederalDTO;
import rh.api.sistema.configuracion.fup.interfaces.ClaveFederalProjection;
import rh.api.sistema.configuracion.fup.interfaces.EmpleadoFupDTO;
import rh.api.sistema.configuracion.fup.interfaces.EmpleadoFupProjection;
import rh.core.persistence.repository.EmpleadoFupRepository;
import rh.core.persistence.repository.TabeSpRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class EmpleadoFupService {

    @Autowired
    private EmpleadoFupRepository repository;

    @Autowired
    private TabeSpRepository tabiSpRepository;

    public EmpleadoFupService(EmpleadoFupRepository repository) {
        this.repository = repository;
    }

    public List<EmpleadoFupDTO> listarEmpleadosFupPorRFC(String rfc) {
        List<EmpleadoFupProjection> projections = repository.listarEmpleadosFupPorRFC(rfc);
        return projections.stream().map(projection -> {
            EmpleadoFupDTO dto = new EmpleadoFupDTO();
            dto.setNombre(projection.getNombre());
//            dto.setPrimerApellido(projection.getPrimerApellido());
//            dto.setSegundoApellido(projection.getSegundoApellido());
            dto.setNumeroEmpleado(projection.getNumeroEmpleado());
            dto.setRegion(projection.getRegion());
            dto.setTipoNomina(projection.getTipoNomina());
            dto.setNumeroSeguroSocial(projection.getNumeroSeguroSocial());
            dto.setCentroDeTrabajo(projection.getCentroDeTrabajo());
            dto.setCurp(projection.getCurp());
            dto.setSexo(projection.getSexo());
            dto.setAntiguedad(projection.getAntiguedad());
            dto.setNivelMaximoPreparacion(projection.getNivelMaximoPreparacion());
            return dto;
        }).collect(Collectors.toList());
    }

 public List<ClaveFederalProjection> obtenerClaveFederalPorCate(String puesto){

        List<ClaveFederalProjection> response = new ArrayList<>();

        try{
            response = tabiSpRepository.listaClavesFederales(puesto.toUpperCase());

        }catch (Exception e){
            log.error("Error en el metodo obtenerClaveFederalPorCate" + e.getMessage());
        }
        return response;
    }

    public List<ClaveFederalProjection> obtenerPlazaPorClaveFederal(String clave){

        List<ClaveFederalProjection> response = new ArrayList<>();

        try{
            response = tabiSpRepository.getDataByCveFed(clave);
        }catch (Exception e){
            log.error("Error en el metodo obtenerClaveFederalPorCate" + e.getMessage());
        }
        return response;
    }

}
