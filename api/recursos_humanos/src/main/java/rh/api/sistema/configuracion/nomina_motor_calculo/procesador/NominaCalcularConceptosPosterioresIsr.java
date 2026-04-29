package rh.api.sistema.configuracion.nomina_motor_calculo.procesador;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoConcepto;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.ConceptoDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.evaluadores.SpELTrace;
import rh.api.sistema.configuracion.nomina_motor_calculo.mapper.ConceptoMapper;
import rh.api.sistema.configuracion.nomina_motor_calculo.model.NominaContexto;
import rh.api.sistema.configuracion.nomina_motor_calculo.model.ParametrosGlobalesNomina;
import rh.api.sistema.configuracion.nomina_motor_calculo.util.NominaAcumuladoresUtil.PercepcionesTotal;

@Service
@RequiredArgsConstructor
@Slf4j
public class NominaCalcularConceptosPosterioresIsr {

    private final NominaCalcularConcepto nominaCalcularConcepto;

    public void calcular(NominaContexto ctx, ParametrosGlobalesNomina parametros,
            PercepcionesTotal totalPercepciones) {

        List<ConceptoDTO> lista = parametros.getLstConceptosPostIsrEmpleadoBase();
        for (int i = 0, size = lista.size(); i < size; i++) {

            var concepto = ConceptoMapper.INSTANCE.clone(lista.get(i));

            BigDecimal importe = nominaCalcularConcepto.calcularMontoConcepto(ctx, parametros.getConceptos(),
                    totalPercepciones,
                    concepto.getTipoRegla(),
                    concepto.getContenidoRegla(),
                    concepto.getMonto(),
                    parametros);

            concepto.setMonto(importe);
            String trace = SpELTrace.getTrace();
            if (trace != null && !trace.isBlank()) {
                concepto.getTraces().add(trace);
            }
            if (concepto.getTipoConcepto().equals(TipoConcepto.DEDUCCION)) {
                ctx.addDeduccion(concepto);
            } else {
                ctx.addPercepcion(concepto);
            }
        }
    }
}
