package rh.api.sistema.configuracion.movimientos;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import rh.api.sistema.configuracion.constantes.EstatusPlaza;
import rh.api.sistema.configuracion.constantes.EstatusTramite;
import rh.api.sistema.configuracion.constantes.TipoMovimientoRevisionNomina;
import rh.api.sistema.configuracion.constantes.Tramite;
import rh.api.sistema.configuracion.fup.EmpleadoFupService;
import rh.api.sistema.configuracion.fup.FupService;
import rh.api.sistema.configuracion.fup.interfaces.EmpleadoFupDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.PlazaEmpleadoPuestoDTO;
import rh.api.sistema.configuracion.tramiteEmpleado.CambiaEstatusTramiteRequest;
import rh.api.sistema.configuracion.tramiteEmpleado.TramiteEmpleadoService;
import rh.api.sistema.configuracion.utils.Utilities;
import rh.core.persistence.model.*;
import rh.core.persistence.repository.*;

import java.util.Date;
import java.util.List;

@Service
public class AplicaMovimientosService {


    @Autowired
    FupRepository fupRepository;
    @Autowired
    FupService fupService;
    @Autowired
    HistoricoPlazasRepository historicoPlazasRepository;
    @Autowired
    NominaMotorEmpleadoPlazaRepository empleadoPlazaRepository;
    @Autowired
    NominaMotorPlazaRepository nominaMotorPlazaRepository;
    @Autowired
    TramiteEmpleadoService tramiteEmpleadoService;
    @Autowired
    EstatusPlazaRepository estatusPlazaRepository;
    @Autowired
    EmpleadoRepository empleadoRepository;
    @Autowired
    private MovimientosFupRepository movimientosFupRepository;
    @Autowired
    private TipoMovimientoFupRepository tipoMovimientoFupRepository;
    @Autowired
    private SustituidoFupRepository sustituidoFupRepository;
    @Autowired
    private FupPlazasNominaRepository fupPlazasNominaRepository;
    @Autowired
    private EmpleadoFupService empleadoFupService;
    @Autowired
    private RecursoFupRepository recursoFupRepository;
    @Autowired
    private MovimientosRevisionNominaRepository movimientosRevisionNominaRepository;
    @Autowired
    private TipoMovimientoRevisionRepository tipoMovimientoRevisionRepository;

    NominaMotorPlazaEntity  plazaNominas;
    EmpleadoEntity  empleado;

    public EmpleadoEntity ejecutaMovimientos( AplicaMovimientosRequest request ){

        TramiteEmpleadoEntity tramiteEmpleado = tramiteEmpleadoService.getTramiteEmpleadoById(request.getIdTramiteEmpleado());

        Tramite tramite = Tramite.get(tramiteEmpleado.getTipoTramite().getId());

        List<FupEntity> fupLst = fupRepository.findByRfcAndIdTramiteEmpleado( request.getRfc(), request.getIdTramiteEmpleado() ).orElseThrow( ()-> new IllegalArgumentException() );

        FupEntity fupResEntity = fupLst.get(fupLst.size() - 1);



        List<EmpleadoFupDTO> datosEmpleado = empleadoFupService.listarEmpleadosFupPorRFC(fupResEntity.getRfc());
        List<MovimientosFupEntity> movimientosFupEntities = movimientosFupRepository
                .findAllByFupId(fupResEntity.getId());
        List<TipoMovimientoFupEntity> tipoMovimientoFupEntities = tipoMovimientoFupRepository
                .findAllByFupId(fupResEntity.getId());
        List<SustituidoFupEntity> sustituidoFupEntities = sustituidoFupRepository
                .findAllByFupId(fupResEntity.getId());
        List<RecursoFupEntity> recursoFupEntities = recursoFupRepository.findAllByFupId(fupResEntity.getId());
        List<FupPlazasNomina> fupPlazasEntities = fupPlazasNominaRepository
                .findAllByFupId(fupResEntity.getId());

        empleado = empleadoRepository.findById(request.getIdRegistroEmpleado().intValue()).orElseThrow(()->new IllegalArgumentException("Empleado no Encontrado"));

        FupEntity fup = fupLst.get(0);

        switch (tramite){
            case Tramite.ALTA_CON_FILIACIÓN -> {
                plazaNominas = nominaMotorPlazaRepository.findById( tramiteEmpleado.getPlazaNominaId() ).orElseThrow(()->new IllegalArgumentException(("plaza no encontrada: "+tramiteEmpleado.getPlazaNominaId())));
                creaMovimientoEstatusPlaza( empleado, plazaNominas, EstatusPlaza.OCUPADA );
                creaRelacionempleadoPlaza( empleado, plazaNominas,EstatusPlaza.OCUPADA, movimientosFupEntities.get(0).getDesde(), movimientosFupEntities.get(0).getHasta() );
                crearMovimientoParaRevisionNomina( TipoMovimientoRevisionNomina.ALTA_EMPLEADO ,empleado, plazaNominas, movimientosFupEntities.get(0).getDesde(), movimientosFupEntities.get(0).getHasta(), fup.getQuincena());
                cambiaEstatusTramite(tramite.getId(), EstatusTramite.FINALIZADO);
            }
            case Tramite.BAJAS_DOCENTES_Y_PAAE -> {

                NominaMotorEmpladoPlazaEntity empleadoPlaza = empleadoPlazaRepository.findLastByEmpleadoId(empleado.getIdNumeroEmpleado()).orElseThrow(()->new IllegalArgumentException("no se encuentra plaza para ese empleado"));
                plazaNominas = nominaMotorPlazaRepository.findById(empleadoPlaza.getPlazaId()).orElseThrow(()->new IllegalArgumentException("No existe Plaza para este empleado"));
                creaMovimientoEstatusPlaza( empleado, plazaNominas, EstatusPlaza.VACANTE );
                finalizaRelacionempleadoPlaza(empleado, plazaNominas);
                crearMovimientoParaRevisionNomina( TipoMovimientoRevisionNomina.BAJA_EMPLEADO ,empleado, plazaNominas, movimientosFupEntities.get(0).getDesde(), movimientosFupEntities.get(0).getHasta(), fup.getQuincena());
                cambiaEstatusTramite(tramite.getId(), EstatusTramite.FINALIZADO);
            }
            default -> throw new IllegalArgumentException("Tramite Inválido");
        }

        empleado = empleadoRepository.findById(request.getIdRegistroEmpleado().intValue()).orElseThrow(()->new IllegalArgumentException("Empledo no Encontrado"));


        return empleado;

    }

    private boolean finalizaRelacionempleadoPlaza( EmpleadoEntity empleado, NominaMotorPlazaEntity plazaNominas){

        NominaMotorEmpladoPlazaEntity empleadoPlaza = empleadoPlazaRepository.findLastByPlazaIdAndEmpleadoId(plazaNominas.getId(), empleado.getIdNumeroEmpleado()).orElseThrow(()->new IllegalArgumentException(("EmpleadoPlaza no encontrada")));
        if(empleadoPlaza != null) {
            empleadoPlaza.setFechaFin(new Date());
            empleadoPlaza.setPeriodoFin(Utilities.getPeriodo(new Date()));
            empleadoPlazaRepository.save(empleadoPlaza);
        }
        return true;
    }

    private boolean creaRelacionempleadoPlaza( EmpleadoEntity empleado, NominaMotorPlazaEntity plazaNominas, EstatusPlaza estatusPlaza, String fechaInicio, String fechaFin ){

        NominaMotorEmpladoPlazaEntity empleadoPlaza = new NominaMotorEmpladoPlazaEntity();

        empleadoPlaza.setPlazaId(plazaNominas.getId());
        empleadoPlaza.setEmpleadoId(empleado.getIdNumeroEmpleado());


        empleadoPlaza.setCentroTrabajoId(plazaNominas.getCentroTrabajo().getId());

        if( fechaInicio != null && fechaInicio.length() > 6 ){
            Date fechaInicioDate = Utilities.getDateFromString(fechaInicio);
            empleadoPlaza.setFechaInicio(fechaInicioDate);
            empleadoPlaza.setPeriodoInicio(Utilities.getPeriodo(fechaInicioDate));
        } else if (fechaInicio != null) {
            empleadoPlaza.setPeriodoInicio(Integer.parseInt(fechaInicio));
        }

        if(fechaFin == null){

            empleadoPlaza.setFechaFin(Utilities.getFechaSiempreVigente());
            empleadoPlaza.setPeriodoFin(Utilities.getPeriodo(empleadoPlaza.getFechaFin()));

        }else {

            if( fechaFin != null && fechaFin.split("-").length > 2 ){
                Date fechaFinDate = Utilities.getDateFromString(fechaFin);
                empleadoPlaza.setFechaFin(fechaFinDate);
                empleadoPlaza.setPeriodoFin(Utilities.getPeriodo(fechaFinDate));
            } else if (fechaInicio != null) {
                empleadoPlaza.setPeriodoFin(Integer.parseInt(fechaInicio));
            }

        }

        empleadoPlaza.setFechaFin(new Date());

        empleadoPlazaRepository.save(empleadoPlaza);
        return true;
    }

    private boolean creaMovimientoEstatusPlaza( EmpleadoEntity empleado, NominaMotorPlazaEntity plazaNominas, EstatusPlaza estatusPlaza){

        if(empleado !=null && plazaNominas != null){

            HistoricoPlazas historicoPlazasAnt = historicoPlazasRepository.getLastRegisterByPlazaId(plazaNominas.getId());
            if(historicoPlazasAnt != null) {
                historicoPlazasAnt.setFechaFin(new Date());
                historicoPlazasRepository.save(historicoPlazasAnt);
            }

            HistoricoPlazas historicoPlazasNew = new HistoricoPlazas();
            historicoPlazasNew.setPlaza( plazaNominas );
            historicoPlazasNew.setEmpleado(empleado);
            historicoPlazasNew.setFechaInicio( new Date() );
            historicoPlazasNew.setEstatus( getEstatusPlaza( estatusPlaza ));
            historicoPlazasRepository.save(historicoPlazasNew);

            plazaNominas.setEstatusId(estatusPlaza.getId());
            nominaMotorPlazaRepository.save(plazaNominas);


        }else{ //
            return false;
        }

        return true;
    }

    private EstatusPlazaEntity getEstatusPlaza( EstatusPlaza  estatusPlaza){
        return estatusPlazaRepository.findById( estatusPlaza.getId() ).orElseThrow(()->new IllegalArgumentException("Estatus No Encontrado"));
    }

    private boolean crearMovimientoParaRevisionNomina(TipoMovimientoRevisionNomina tipoMovRev, EmpleadoEntity empleado, NominaMotorPlazaEntity plazaNominas, String fechaInicio, String fechaFin, String  periodo){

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


        movimientosRevisionNominaRepository.save(movimiento);

        return true;
    }

    private void cambiaEstatusTramite(Integer tramiteId, EstatusTramite estatus){

        CambiaEstatusTramiteRequest request = new CambiaEstatusTramiteRequest();
        request.setEstatus(estatus.getStr());
        request.setIdTramiteEmpleado(tramiteId);
        tramiteEmpleadoService.actualizaEstatusTramite(request);

    }

}
