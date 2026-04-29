package rh.api.sistema.configuracion.nomina_motor_calculo.procesador;
import lombok.RequiredArgsConstructor;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoCalculo;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoConceptoPercepcion;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.ConceptoDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.evaluadores.SpELTrace;
import rh.api.sistema.configuracion.nomina_motor_calculo.model.NominaContexto;
import rh.api.sistema.configuracion.nomina_motor_calculo.model.ParametrosGlobalesNomina;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NominaPercepcionService {

    private static final Logger LOGGER = LoggerFactory.getLogger(NominaPercepcionService.class);

    private final NominaCalcularConcepto nominaCalcularConcepto;

    public void calcular(NominaContexto ctx, ParametrosGlobalesNomina parametros) {
        LOGGER.debug("Inicio del cálculo de percepciones por empleado.");

        List<ConceptoDTO> percepcionesNoTabularesOrdenadas = ctx.getResultadoNomina().getPercepciones().stream()
                .filter(concepto -> concepto.getTipo() != TipoConceptoPercepcion.TABULAR)
                .sorted(Comparator.comparing(ConceptoDTO::getOrdenEjecucion, Comparator.nullsFirst(Integer::compareTo)))
                .toList();
        
        percepcionesNoTabularesOrdenadas.forEach(concepto -> {
            if (TipoCalculo.FORMULA_CONCEPTO.equals(concepto.getTipoCalculo())) {
    
                BigDecimal importeCalculado = nominaCalcularConcepto.calcularMontoConcepto(ctx,parametros.getConceptos(),concepto.getTipoRegla(),concepto.getContenidoRegla(),concepto.getMonto(),parametros);
                concepto.setMonto(importeCalculado);
                String trace = SpELTrace.getTrace();
                if (trace != null && !trace.isBlank()) {
                    concepto.getTraces().add(trace);
                }
                LOGGER.debug("Percepción calculada para [{}]: {}", concepto, importeCalculado);
            }
        });

        LOGGER.debug("Cálculo de percepciones completado.");
    }
}
