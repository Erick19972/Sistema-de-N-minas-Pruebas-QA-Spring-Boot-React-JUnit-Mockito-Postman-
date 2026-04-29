package rh.api.sistema.configuracion.nomina_motor_cat_puestos;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import lombok.extern.slf4j.Slf4j;
import rh.api.sistema.configuracion.nomina_motor_cat_puestos.dtos.DatosCatPuestosDTO;
import rh.api.sistema.configuracion.nomina_motor_cat_puestos.dtos.DatosCategoriaDTO;
import rh.api.sistema.configuracion.nomina_motor_cat_puestos.dtos.TabuladorSueldoInterinoDTO;
import rh.api.sistema.configuracion.nomina_motor_tabuladores.NominaMotorTabuladoresService;
import rh.core.persistence.model.MotorNominaCategoriaCatEntity;
import rh.core.persistence.model.NominaMotorCatPuestoEntity;
import rh.core.persistence.model.NominaMotorTabuladoresEntity;
import rh.core.persistence.model.VacantesEntity;
import rh.core.persistence.repository.MotorNominaClaveFederalRepository;
import rh.core.persistence.repository.NominaMotorCatPuestoRepository;

import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class NominaMotorCatPuestosService {

    @Autowired
    private NominaMotorCatPuestoRepository nomCatPuestosRepository;

    @Autowired
    private MotorNominaClaveFederalRepository nomCatClaveFederalRepository;

    @Autowired
    private NominaMotorTabuladoresService nominaMotorTabuladoresService;

    
    public NominaMotorCatPuestoEntity getCatPuestoById(Long id){

        Optional<NominaMotorCatPuestoEntity> puesto = nomCatPuestosRepository.findById(id);
        if(!puesto.isPresent()){
            throw new IllegalArgumentException("El puesto no es localizado.");
        }

        return puesto.get();
    }

     public List<DatosCatPuestosDTO> getPuestoByCveFed(String cvefed) {

        try {

            if (cvefed == null || cvefed.trim().isEmpty()) {
                    throw new IllegalArgumentException("La cvefed no puede ser nula o vacío.");
            }

            List<DatosCatPuestosDTO> puestos = nomCatPuestosRepository.getCatPuestoByCveFed(cvefed);

            return puestos;
        } catch (Exception e) {
            log.error("Error al obtener vacantes: {}", e.getMessage(), e);
            return null;
        }
    }

    public List<DatosCategoriaDTO> getCategoriasByCveFedAndPuestoId(String cvefed, Integer idPuesto) {

        try {

            if (cvefed == null || cvefed.trim().isEmpty()) {
                    throw new IllegalArgumentException("La cvefed no puede ser nula o vacío.");
            }
            if (idPuesto == null || idPuesto == 0) {
                    throw new IllegalArgumentException("La idPuesto no puede ser nula o vacío.");
            }

            List<DatosCategoriaDTO> categorias = nomCatPuestosRepository.getCatPuestoByCveFed(cvefed, idPuesto);

            return categorias;
        } catch (Exception e) {
            log.error("Error al obtener vacantes: {}", e.getMessage(), e);
            return null;
        }
    }

    public TabuladorSueldoInterinoDTO getCategoriasByCveFedAndPuestoAndCat(String cvefed, String puesto, String categoria) {

        try {

            List<DatosCatPuestosDTO> puestos = null;
            List<NominaMotorTabuladoresEntity> tabuladores = null;
            TabuladorSueldoInterinoDTO tabuladorSueldoInterino = new TabuladorSueldoInterinoDTO();

            if (cvefed == null || cvefed.trim().isEmpty()) {
                throw new IllegalArgumentException("La cvefed no puede ser nula o vacío.");
            }
            if (puesto == null || puesto.isEmpty()) {
                throw new IllegalArgumentException("La puesto no puede ser nula o vacío.");
            }
            if (categoria == null || categoria.isEmpty()) {
                categoria = "";
            }

            puestos = nomCatPuestosRepository.getCatPuestoByCveFedAndPuestoAndCat(cvefed, puesto, categoria);

            if (puestos != null && !puestos.isEmpty()) {
                tabuladores = nominaMotorTabuladoresService.getSueldoTabuladorInterinos(puestos.get(0).getClaveFederalId().longValue(), puestos.get(0).getPuestoId().longValue(), puestos.get(0).getCategoriaId().longValue());
            }

            if (tabuladores == null || tabuladores.isEmpty()){

                if (!categoria.equals("")) {
                    String catTemp = "";
                    puestos = nomCatPuestosRepository.getCatPuestoByCveFedAndPuestoAndCat(cvefed, puesto, catTemp);
                    if (puestos != null && !puestos.isEmpty()) {
                        tabuladores = nominaMotorTabuladoresService.getSueldoTabuladorInterinos(puestos.get(0).getClaveFederalId().longValue(), puestos.get(0).getPuestoId().longValue(), puestos.get(0).getCategoriaId().longValue());
                    }
                }

            }

            if (tabuladores == null || tabuladores.isEmpty()){

                if (!categoria.equals("")) {
                    String catTemp = "";

                    String puestoStr = puesto+" "+categoria;

                    puestos = nomCatPuestosRepository.getCatPuestoByCveFedAndPuestoAndCat(cvefed, puesto, catTemp);
                    if (puestos != null && !puestos.isEmpty()) {
                        tabuladores = nominaMotorTabuladoresService.getSueldoTabuladorInterinos(puestos.get(0).getClaveFederalId().longValue(), puestos.get(0).getPuestoId().longValue(), puestos.get(0).getCategoriaId().longValue());
                    }
                }

            }

            if (tabuladores != null && !tabuladores.isEmpty()) {
                tabuladorSueldoInterino.setPuesto(puestos.get(0));
                tabuladorSueldoInterino.setTabulador(tabuladores.get(0));
            }else{

                tabuladores = nominaMotorTabuladoresService.findByTipoTabuladorIdAndCveFedAndPuestoAndCategoriaAndPercepcionId(cvefed, puesto, categoria);

                if (tabuladores == null || tabuladores.isEmpty()){
                    tabuladores = nominaMotorTabuladoresService.findByTipoTabuladorIdAndCveFedAndPuestoAndCategoriaAndPercepcionId(cvefed, puesto, "");
                }

                if (tabuladores == null || tabuladores.isEmpty()){
                    tabuladores = nominaMotorTabuladoresService.findByTipoTabuladorIdAndCveFedAndPuestoAndCategoriaAndPercepcionId(cvefed, puesto+" "+categoria, "");
                }

                if(tabuladores != null && !tabuladores.isEmpty()){

                    NominaMotorCatPuestoEntity catPuesto = new NominaMotorCatPuestoEntity();

                    catPuesto.setCategoriaId( Integer.parseInt(tabuladores.get(0).getCategoria().getId()+""));
                    catPuesto.setPuestoId( Integer.parseInt(tabuladores.get(0).getPuesto().getId()+""));
                    catPuesto.setClaveFederalId( Integer.parseInt(tabuladores.get(0).getCveFed().getId()+""));

                    nomCatPuestosRepository.save(catPuesto);

                    puestos = nomCatPuestosRepository.getCatPuestoByCveFedAndPuestoAndCat(tabuladores.get(0).getCveFed().getCvefed(), tabuladores.get(0).getPuesto().getName(), tabuladores.get(0).getCategoria().getName());

                    tabuladorSueldoInterino.setPuesto(puestos.get(0));
                    tabuladorSueldoInterino.setTabulador(tabuladores.get(0));

                }

            }

            return tabuladorSueldoInterino;

        } catch (Exception e) {
            log.error("Error al obtener vacantes: {}", e.getMessage(), e);
            return null;
        }
    }

    public ResponseEntity<?> getPuestosAll() {
        return ResponseEntity.ok(nomCatPuestosRepository.findAll());
    }
    

    public ResponseEntity<?> getClaveFederalAll(){
         return ResponseEntity.ok(nomCatClaveFederalRepository.findAll());
    }
}
