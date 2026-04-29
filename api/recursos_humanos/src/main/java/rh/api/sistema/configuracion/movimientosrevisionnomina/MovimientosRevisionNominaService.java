package rh.api.sistema.configuracion.movimientosrevisionnomina;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import rh.api.sistema.configuracion.constantes.TipoMovimientoRevisionNomina;
import rh.api.sistema.configuracion.utils.Utilities;
import rh.core.persistence.model.EmpleadoEntity;
import rh.core.persistence.model.MovimientosRevisionNominaEntity;
import rh.core.persistence.model.NominaMotorPlazaEntity;
import rh.core.persistence.model.TipoMovimientoRevisionNominaEntity;
import rh.core.persistence.repository.MovimientosRevisionNominaRepository;
import rh.core.persistence.repository.TipoMovimientoRevisionRepository;

import java.util.Date;
import java.util.List;

@Service
public class MovimientosRevisionNominaService {

    @Autowired
    MovimientosRevisionNominaRepository repository;

    @Autowired
    private TipoMovimientoRevisionRepository tipoMovimientoRevisionRepository;

    public List<MovimientosRevisionNominaEntity> getMovimientosRevisionPorPeriodo(Integer periodo){

        return repository.findAllByPeriodoInicioAplicacion(periodo);

    }

    public boolean crearMovimientoParaRevisionNomina(TipoMovimientoRevisionNomina tipoMovRev, EmpleadoEntity empleado, NominaMotorPlazaEntity plazaNominas, String fechaInicio, String fechaFin, String  periodo){

        MovimientosRevisionNominaEntity movimiento = new MovimientosRevisionNominaEntity();

        movimiento.setEmpleado(empleado);
        movimiento.setPlaza(plazaNominas);

        if( fechaInicio != null && fechaInicio.length() > 6 ){
            Date fechaInicioDate = Utilities.getDateFromString(fechaInicio);
            movimiento.setFechaInicio(fechaInicioDate);
        }

        if( fechaFin != null && fechaFin.length() > 6){
            Date fechaFinDate = Utilities.getDateFromString(fechaFin);
            movimiento.setFechaFin(fechaFinDate);
        }

        movimiento.setPeriodoInicioAplicacion(Integer.parseInt(periodo));

        TipoMovimientoRevisionNominaEntity tipo =tipoMovimientoRevisionRepository.findById(tipoMovRev.getId()).orElseThrow(()->new IllegalArgumentException("tipoMovimientoRevisionNotFound"));
        movimiento.setTipo(tipo);


        repository.save(movimiento);

        return true;
    }

}
