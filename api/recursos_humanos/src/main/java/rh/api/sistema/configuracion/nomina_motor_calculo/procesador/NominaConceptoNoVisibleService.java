package rh.api.sistema.configuracion.nomina_motor_calculo.procesador;

import java.math.BigDecimal;
import java.util.List;


import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

import rh.api.sistema.configuracion.nomina_motor_calculo.dto.ConceptoDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.evaluadores.SpELTrace;
import rh.api.sistema.configuracion.nomina_motor_calculo.model.NominaContexto;
import rh.api.sistema.configuracion.nomina_motor_calculo.model.ParametrosGlobalesNomina;
import rh.api.sistema.configuracion.nomina_motor_calculo.util.NominaAcumuladoresUtil.PercepcionesTotal;

@Service
@RequiredArgsConstructor
public class NominaConceptoNoVisibleService {

    private final NominaCalcularConcepto nominaCalcularConcepto;

    public void calcular(NominaContexto ctx, ParametrosGlobalesNomina parametros,
            PercepcionesTotal totalPercepciones) {

        if (ctx.getResultadoNomina().getPercepcionesNoVisiblesRecibo() != null &&
                !ctx.getResultadoNomina().getPercepcionesNoVisiblesRecibo().isEmpty()) {
 

                List<ConceptoDTO> conceptos = ctx.getResultadoNomina().getPercepcionesNoVisiblesRecibo();
                for (ConceptoDTO concepto : conceptos) {
   
                        BigDecimal netoConcepto= nominaCalcularConcepto.calcularMontoConcepto(ctx, parametros.getConceptos(),
                        totalPercepciones,
                        concepto.getTipoRegla(),
                        concepto.getContenidoRegla(),
                        concepto.getMonto(),
                        parametros);

                        concepto.setMonto(netoConcepto);
                        String trace = SpELTrace.getTrace();
                        if (trace != null && !trace.isBlank()) {
                            concepto.getTraces().add(trace);
                        }
                }
            
        }
    }


}
