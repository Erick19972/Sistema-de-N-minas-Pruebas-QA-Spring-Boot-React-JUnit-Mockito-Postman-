package rh.api.sistema.configuracion.estructura_organizacional;

import com.poiji.bind.Poiji;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataRetrievalFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rh.api.sistema.configuracion.estructura_organizacional.response.EstructuraOrganizacionalResponse;
import rh.core.exception.ApiException;
import rh.core.persistence.model.EstructuraOrganizacionalEntity;
import rh.core.persistence.model.TipoEscuelaEntity;
import rh.core.persistence.repository.EstructuraOrganizacionalRepository;
import rh.core.persistence.repository.TipoEscuelaRepository;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Slf4j
public class EstructuraOrganizacionalService {

    @Autowired
    private EstructuraOrganizacionalRepository estructuraOrganizacionalRepository;

    @Autowired
    private TipoEscuelaRepository tipoEscuelaRepository;

    public EstructuraOrganizacionalEntity guardarEstructuraOrganizacional(final EstructuraOrganizacionalEntity request) throws Exception{
        try{
            if(request == null){
                throw new IllegalArgumentException("El request no puede ser null");
            }else{
                return estructuraOrganizacionalRepository.save(request);
            }
        } catch (Exception e) {
            log.error("Error al guardar una Estructura Organizacional: {}", e.getMessage(), e);
            throw new Exception("Ocurrio un error inesperado al guardar la estructura Organizacioanl", e);
        }
    }

    public List<EstructuraOrganizacionalEntity> obtenerListaEstructurasOrganizacionales() throws Exception {
        try {
            return estructuraOrganizacionalRepository.findAll();
        } catch (DataAccessException e) {
            log.error("Error al obtenes la lista de Estructuras Organizacionales: {}", e.getMessage(), e);
            throw new DataRetrievalFailureException(
                    "Ocurrio un error al obtener la lista de Estructuras Organizacionales.", e);
        } catch (Exception e) {
            log.error("Error inesperado en el metodo obtenerListaEstructurasOrganizacionales: {}", e.getMessage(), e);
            throw new Exception("Ocurrio un errir inesperad al obtener la lista de tipos de movimiento", e);
        }
    }

    public List<EstructuraOrganizacionalEntity> obtenerListaEstructurasOrganizacionalesPorTipo(String tipo)throws Exception{
        try{
            return estructuraOrganizacionalRepository.findAllByTipo(tipo);
        }catch (DataAccessException e){
            log.error("Error al obtenes la lista de Estructuras Organizacionales: {}", e.getMessage(), e);
            throw new DataRetrievalFailureException("Ocurrio un error al obtener la lista de Estructuras Organizacionales.", e);
        }catch (Exception e){
            log.error("Error inesperado en el metodo obtenerListaEstructurasOrganizacionales: {}", e.getMessage(), e);
            throw new Exception("Ocurrio un errir inesperad al obtener la lista de tipos de movimiento", e);
        }
    }

    public ResponseEntity<?> obtenerEstructuraPorId(final Long id) throws Exception{
        try{
            Optional<EstructuraOrganizacionalEntity> resulE = estructuraOrganizacionalRepository.findById(id);
            if(resulE.isEmpty())
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No se encontro la estructura organizacional");
            else
                return ResponseEntity.ok(resulE.get());
        } catch (Exception e) {
            log.error("Error inesperado en el metodo obtenerEstructuraPorId: {}", e.getMessage(), e);
            throw new Exception("Ocurrio un error inesperado al obtener la Estructura Organizacional ", e);
        }
    }

    public EstructuraOrganizacionalEntity obtenerEstructuraPorTipo(final String tipo) throws Exception {
        try {
            if (tipo == null)
                throw new IllegalArgumentException("El tipo de Estructura Organizacional no puede ser null.");

            Optional<EstructuraOrganizacionalEntity> resultE = Optional.ofNullable(estructuraOrganizacionalRepository.findByTipo(tipo));
            if (resultE.isEmpty())
                throw new ApiException("No se encontraron datos para el tipo ingrasado");

            EstructuraOrganizacionalEntity response = resultE.get();

            return  response;
        }catch (Exception e){
            log.error("Ocurrio un error inesperado en el metodo obtenerEstructuraPorTipo: {}", e.getMessage(), e);
            throw new Exception("Ocurrio un error inesperado al obtener la estructura Oranizacional");
        }
    }

    @Transactional
    public EstructuraOrganizacionalEntity actualizarEstructuraOrganizacional(final EstructuraOrganizacionalEntity request) throws Exception{
        try{
            if(request == null)
                throw new IllegalArgumentException("El request no puede ser null");

            Optional<EstructuraOrganizacionalEntity> resulE = estructuraOrganizacionalRepository
                    .findById(request.getId());

            if(resulE.isEmpty())
                throw new Exception("No se encontraron los datos del Id solicitado");
            else {
                EstructuraOrganizacionalEntity estructura = resulE.get();
                actualizarEstructuraOrganizacional(estructura, request);
                return estructuraOrganizacionalRepository.saveAndFlush(estructura);
            }
        }catch (Exception e){
            log.error("Ocurrio un error inesperado al actualizar los datos de la estructura organizacional: {}", e.getMessage(), e);
            throw new Exception("Ocurrio un error inesperado al actualizar los datos de la estructura organizacional");
        }
    }

    @Transactional
    public EstructuraOrganizacionalResponse eliminarTipoMovimiento(final Long id)throws Exception{
        try{
            Optional<EstructuraOrganizacionalEntity> estructura = estructuraOrganizacionalRepository.findById(id);
            EstructuraOrganizacionalResponse response = new EstructuraOrganizacionalResponse();

            if(estructura.isEmpty()){
                throw new Exception("No se encontraron los datos del Id solicitado");
            }else{
                estructuraOrganizacionalRepository.delete(estructura.get());
                response.setMensaje("Datos eliminados correctamente");
                return response;
            }
        }catch (Exception e){
            log.error("Ocurrio un error inesperado al eliminar la estructura organizacional: {}", e.getMessage(),e);
            throw new Exception("Error unesperado en el metodo EliminarTipoMovimiento");
        }
    }

    public List<EstructuraOrganizacionalEntity> guardarCargaMasivaEstructuraOrganizacional(File file) throws Exception{
        try{
            List<EstructuraOrganizacionalExcelData> data = Poiji.fromExcel(file, EstructuraOrganizacionalExcelData.class);

            int incidencias = 0;
            for(EstructuraOrganizacionalExcelData validar : data){
                if(!verificarTipo(validar.getTipo())){
                    incidencias++;
                }
            }

            if (incidencias > 0){
                log.error("Se entontraron "+ incidencias + " incidencias en la columna tipo");
                throw new Exception("Error al guardar datos se encontraron " + incidencias + " en la columna tipo");
            }else{
                return estructuraOrganizacionalRepository.saveAll(mapToEntity(data));

            }
        }catch (Exception e){
            log.error("Ocurrio un error inesperado en el metodo guardarCargaMsivaEstructuraOrganizacional. {}", e.getMessage(), e);
            throw new IOException("Ocurrio un error al guardar los datos del archivo");
        }
    }


    private boolean verificarTipo(String tipo){
        TipoEscuelaEntity tipoEscuela = tipoEscuelaRepository.findByNombre(tipo);
        return tipoEscuela != null;
    }

    public List<EstructuraOrganizacionalEntity> mapToEntity(List<EstructuraOrganizacionalExcelData> request){
        ModelMapper modelMapper = new ModelMapper();

        return (request.stream()
                .map(data -> modelMapper.map(data, EstructuraOrganizacionalEntity.class))
                .collect(Collectors.toList()));
    }

    public void actualizarEstructuraOrganizacional(EstructuraOrganizacionalEntity estructura, EstructuraOrganizacionalEntity request){
        estructura.setCategoria(request.getCategoria());
        estructura.setFuncion(request.getFuncion());
        estructura.setPersonal(request.getPersonal());
        estructura.setTipo(request.getTipo());
        estructura.setUno(request.getUno());
        estructura.setDos(request.getDos());
        estructura.setTres(request.getTres());
        estructura.setCuatro(request.getCuatro());
        estructura.setCinco(request.getCinco());
        estructura.setSeis(request.getSeis());
        estructura.setSiete(request.getSiete());
        estructura.setOcho(request.getOcho());
        estructura.setNueve(request.getNueve());
        estructura.setDiez(request.getDiez());
        estructura.setOnce(request.getOnce());
        estructura.setDoce(request.getDoce());
        estructura.setTrece(request.getTrece());
        estructura.setCatorce(request.getCatorce());
        estructura.setQuince(request.getQuince());
        estructura.setDieciseis(request.getDieciseis());
        estructura.setDiecisiete(request.getDiecisiete());
        estructura.setDieciocho(request.getDieciocho());
        estructura.setDiecinueve(request.getDiecinueve());
        estructura.setVeinte(request.getVeinte());
    }
}
