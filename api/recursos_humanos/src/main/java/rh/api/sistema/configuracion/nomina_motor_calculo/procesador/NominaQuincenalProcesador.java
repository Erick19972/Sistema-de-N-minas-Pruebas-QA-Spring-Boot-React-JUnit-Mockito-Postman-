package rh.api.sistema.configuracion.nomina_motor_calculo.procesador;



import org.springframework.stereotype.Component;

import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoEmpleadoPlaza;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.ConceptoDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.mapper.ConceptoMapper;
import rh.api.sistema.configuracion.nomina_motor_calculo.model.NominaContexto;
import rh.api.sistema.configuracion.nomina_motor_calculo.model.ParametrosGlobalesNomina;
import rh.api.sistema.configuracion.nomina_motor_calculo.model.ResultadoNomina;
import rh.api.sistema.configuracion.nomina_motor_calculo.service.NominaMotorTotalesService;
import rh.api.sistema.configuracion.nomina_motor_calculo.util.NominaAcumuladoresUtil.PercepcionesTotal;


@Component
public class NominaQuincenalProcesador extends NominaProcesadorTemplate {



    public NominaQuincenalProcesador(
            NominaValidacionService nominaValidacionService,
            NominaPercepcionService nominaPercepcionService,
            NominaDeduccionService nominaDeduccionService,
            NominaIsrService nominaIsrService,
            NominaCalcularConceptosPosterioresIsr nominaCalcularConceptosPosterioresIsr,
            NominaTotalesService nominaTotalesService,
            NominaMotorTotalesService nominaMotorTotalesService,
            NominaDatosAuxiliaresService nominaDatosAuxiliaresService,
            NominaPercepcionesPiramidadasService nominaPercepcionesPiramidadasService,
            NominaConceptoNoVisibleService nominaConceptoNoVisibleService,
            NominaConceptIsrPersonalizado nominaConceptIsrPersonalizado
    ) {
        super(
            nominaValidacionService,
            nominaPercepcionService,
            nominaDeduccionService,
            nominaIsrService,
            nominaCalcularConceptosPosterioresIsr,
            nominaTotalesService,
            nominaMotorTotalesService,
            nominaDatosAuxiliaresService,
            nominaPercepcionesPiramidadasService,
            nominaConceptoNoVisibleService,
            nominaConceptIsrPersonalizado
            );
    }

    @Override
    protected void guardarResultado(NominaContexto ctx,ParametrosGlobalesNomina parametros) {
        ResultadoNomina resultado = ctx.getResultadoNomina();
        
        if (resultado == null) {
            throw new IllegalArgumentException("El contexto no contiene resultado de nomina.");
        }
        nominaMotorTotalesService.persistirCalculoNomina(resultado,ctx.isReprocesamiento(),parametros.getQuincena());
    }



    @Override
    protected void cargarDatosAuxiliares(NominaContexto ctx,ParametrosGlobalesNomina parametros) {
        nominaDatosAuxiliaresService.cargarDatosAuxiliares(ctx,parametros);
        if (ctx.getTipoEmpleadoPlaza().equals(TipoEmpleadoPlaza.BASE)) {
           
            if (parametros.getConceptoNoVisibleBase() == null || parametros.getConceptoNoVisibleBase() .isEmpty()) return;

            for (ConceptoDTO c : parametros.getConceptoNoVisibleBase() ) {
                if (c == null) continue; // si pudiera venir null
                ConceptoDTO concepto = ConceptoMapper.INSTANCE.clone(c);
                ctx.addPercepcionNoVisiblesRecibo(concepto);
            }

        }
    }


    @Override
    protected void procesarConceptosPosterioresIsr(NominaContexto ctx, ParametrosGlobalesNomina parametros,
            PercepcionesTotal totalPercepciones) {
        if (ctx.getTipoEmpleadoPlaza().equals(TipoEmpleadoPlaza.BASE)) {
            nominaCalcularConceptosPosterioresIsr.calcular(ctx, parametros, totalPercepciones);
        }
    }


}
