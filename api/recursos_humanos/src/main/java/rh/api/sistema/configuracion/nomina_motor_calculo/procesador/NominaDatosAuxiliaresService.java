package rh.api.sistema.configuracion.nomina_motor_calculo.procesador;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoConcepto;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoEmpleadoPlaza;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoTabulador;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.ConceptoDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.PlazaEmpleadoPuestoDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.model.NominaContexto;
import rh.api.sistema.configuracion.nomina_motor_calculo.model.ParametrosGlobalesNomina;
import rh.api.sistema.configuracion.nomina_motor_calculo.service.NominaMotorPercepcionService;

@Service
@RequiredArgsConstructor
public class NominaDatosAuxiliaresService {
    private final NominaMotorPercepcionService nominaMotorPercepcionService;



    public void cargarDatosAuxiliares(NominaContexto ctx,ParametrosGlobalesNomina parametros) {
        PlazaEmpleadoPuestoDTO plaza = ctx.getPlaza();
        Long idTabulador = ctx.getTabulador().getId();

        TipoTabulador tabulador = TipoTabulador.CON_PLAN;

        //Los empleados interinos no tienen tabulador sin plan
        if(!ctx.getTipoEmpleadoPlaza().equals(TipoEmpleadoPlaza.INTERINO)){
            List<ConceptoDTO> percepcionesTabuladorSinPlan = nominaMotorPercepcionService.retrieveConceptosByTabulatorFilter(
                plaza.getCategoriaId(),
                plaza.getClaveFederalId(),
                plaza.getPuestoId(),
                TipoTabulador.SIN_PLAN.getCodigo(),
                parametros.getQuincena(),
                idTabulador
            );

        
            if (percepcionesTabuladorSinPlan != null && !percepcionesTabuladorSinPlan.isEmpty()) {
                ctx.addPercepcionesSinPlan(percepcionesTabuladorSinPlan);
            }
        }else{
            tabulador = TipoTabulador.INTERINO;
        }


        // Carga percepciones por tabulador
        List<ConceptoDTO> percepcionesTabulador = nominaMotorPercepcionService.retrieveConceptosByTabulatorFilter(
            plaza.getCategoriaId(),
            plaza.getClaveFederalId(),
            plaza.getPuestoId(),
            tabulador.getCodigo(),
            parametros.getQuincena(),
            idTabulador
        );

        if (percepcionesTabulador != null && !percepcionesTabulador.isEmpty()) {
            ctx.addPercepciones(percepcionesTabulador);
        }


    

        // Carga conceptos asociados al empleado
        List<ConceptoDTO> conceptosOficio = nominaMotorPercepcionService.findConceptosByEmpleadoId(ctx.getIdEmpleado(), parametros.getQuincena());
        if (conceptosOficio == null || conceptosOficio.isEmpty()) {
            return;
        }

        conceptosOficio.stream()
            .filter(Objects::nonNull)
            .forEach(concepto -> {
                if (TipoConcepto.PERCEPCION.equals(concepto.getTipoConcepto())) {
                    procesarPercepcion(ctx, concepto);
                } else if (TipoConcepto.DEDUCCION.equals(concepto.getTipoConcepto())) {
                    ctx.addDeduccion(concepto);
                }
            });
    }

    private void procesarPercepcion(NominaContexto ctx, ConceptoDTO concepto) {
        boolean esPiramidal       = Boolean.TRUE.equals(concepto.getPiramidal());
        boolean esVisibleEnRecibo = Boolean.TRUE.equals(concepto.getVisibleRecibo());
        boolean esPersonalizarIsr = Boolean.TRUE.equals(concepto.getIsrPersonalizado());
        if (!esVisibleEnRecibo) {
            ctx.addPercepcionNoVisiblesRecibo(concepto);
        } else if (esPersonalizarIsr) {
            ctx.addPercepcion(concepto);
            ctx.addPercepcionIsrPersonalizado(concepto);
        }  else if (esPiramidal) {
            ctx.addPercepcionPiramidalMensual(concepto);
        } else {
            ctx.addPercepcion(concepto);
        }
    }
}
