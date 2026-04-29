package rh.api.sistema.configuracion.nomina_motor_calculo.util;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import lombok.Getter;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.NominaConstants;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.SpELVariables;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.ConceptoDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.model.NominaContexto;
import rh.api.sistema.configuracion.nomina_motor_calculo.model.ParametrosGlobalesNomina;


/**
 * Utilidades para acumulación y procesamiento de percepciones en cálculos de nómina.
 */
public final class NominaAcumuladoresUtil {

    private NominaAcumuladoresUtil() {
        // Clase utilitaria: previene instanciación
    }

    /**
     * Recorre una lista de percepciones para acumular sumas relevantes
     * y recolectar conceptos piramidales, independientemente del cálculo que se realice.
     *
     * @param percepciones lista de percepciones a procesar
     * @return un objeto AcumuladoresPercepciones con los valores acumulados
     */
    public static PercepcionesTotal calcularTotalesPercepciones(NominaContexto ctx, ParametrosGlobalesNomina parametros) {
        List<ConceptoDTO>  percepciones = ctx.getResultadoNomina().getPercepciones();

        if (percepciones == null || percepciones.isEmpty()) {
            return crearTotalesVacios();
        }


        BigDecimal sumaPercepcionesGravablesConPlan = BigDecimal.ZERO;
        BigDecimal sumaPercepcionesGravablesSinPlan = BigDecimal.ZERO;
        BigDecimal sumaSalarioConPlan = BigDecimal.ZERO;
        BigDecimal sumaIsssteZac = BigDecimal.ZERO;
        BigDecimal sumaTotalPercepciones = BigDecimal.ZERO;
        BigDecimal sumaSalarioSinPlan = BigDecimal.ZERO;
        BigDecimal sumaTabuladoresPlan = BigDecimal.ZERO;
        BigDecimal sumaTabuladoresSinPlan = BigDecimal.ZERO;
        List<ConceptoDTO> conceptosPiramidales = new ArrayList<>();

        //Estructura de traza agrupada por variable
        Map<String, List<String>> traceGroups = new LinkedHashMap<>();
        
        for (ConceptoDTO concepto : percepciones) {
            BigDecimal monto = concepto.getMonto();
            if (monto == null) continue;
            sumaTotalPercepciones = sumaTotalPercepciones.add(monto);

            // Gravables con plan
            if (aplicaPercepcionGravable(concepto)) {
                sumaPercepcionesGravablesConPlan = sumaPercepcionesGravablesConPlan.add(monto);
                appendTrace(traceGroups, SpELVariables.P_TOTAL_PERCEPCIONES_GRAVABLES,
                        String.format("P-%s - %s", concepto.getCodigoEstatal(),monto));

            }
            // Gravables sin plan (desde tabulador esperado = false)
            if (aplicaPercepcionGravableFiltroTabulador(concepto,false)) {
                sumaPercepcionesGravablesSinPlan = sumaPercepcionesGravablesSinPlan.add(monto);
                appendTrace(traceGroups, SpELVariables.P_TOTAL_PERCEPCIONES_GRAVABLES_SIN_PLAN,
                        String.format("P-%s - %s", concepto.getCodigoEstatal(),monto));

            }

            sumaSalarioConPlan = acumularSalario(concepto, monto, sumaSalarioConPlan,parametros.getConceptoEstatalSueldo());

            // ISSSTEZAC
            if (Boolean.TRUE.equals(concepto.getIsssteZac())) {
                sumaIsssteZac = sumaIsssteZac.add(monto);
                appendTrace(traceGroups, SpELVariables.P_TOTAL_PERCEPCIONES_ISSSTEZAC,
                        String.format("P-%s - %s", concepto.getCodigoEstatal(),monto));
            }

            // Tabulador plan
            if (Boolean.TRUE.equals(concepto.getDesdeTabulador())) {
                sumaTabuladoresPlan = sumaTabuladoresPlan.add(monto);
                appendTrace(traceGroups, SpELVariables.P_TABULARES_PLAN,
                        String.format("P-%s - %s", concepto.getCodigoEstatal(),monto));
            }

            recolectarPiramidales(concepto, conceptosPiramidales);
        }


        List<ConceptoDTO>  percepcionesSinPlan = ctx.getResultadoNomina().getPercepcionesSinPlan();

        if (percepcionesSinPlan != null && !percepcionesSinPlan.isEmpty()) {
            for (ConceptoDTO concepto : percepcionesSinPlan) {
                BigDecimal monto = concepto.getMonto();
                if (monto == null) continue;
                sumaSalarioSinPlan = acumularSalario(concepto, monto, sumaSalarioSinPlan,parametros.getConceptoEstatalSueldo());

                if (aplicaPercepcionGravable(concepto)) {
                    sumaPercepcionesGravablesSinPlan = sumaPercepcionesGravablesSinPlan.add(monto);
                    appendTrace(traceGroups, SpELVariables.P_TOTAL_PERCEPCIONES_GRAVABLES_SIN_PLAN,
                            String.format("P-%s - %s", concepto.getCodigoEstatal(),monto));
                }

                if (Boolean.TRUE.equals(concepto.getDesdeTabulador())) {
                    sumaTabuladoresSinPlan = sumaTabuladoresSinPlan.add(monto);
                    appendTrace(traceGroups, SpELVariables.P_TABULARES_SIN_PLAN,
                            String.format("P-%s - %s", concepto.getCodigoEstatal(),monto));
                }
            }
        }

        //Mapa de sumatorias reales por variable
        Map<String, BigDecimal> sumatorias = new LinkedHashMap<>();
        sumatorias.put(SpELVariables.P_TOTAL_PERCEPCIONES_GRAVABLES, sumaPercepcionesGravablesConPlan);
        sumatorias.put(SpELVariables.P_TOTAL_PERCEPCIONES_GRAVABLES_SIN_PLAN , sumaPercepcionesGravablesSinPlan);
        sumatorias.put(SpELVariables.P_TOTAL_PERCEPCIONES_ISSSTEZAC , sumaIsssteZac);
        sumatorias.put(SpELVariables.P_TABULARES_PLAN , sumaTabuladoresPlan);
        sumatorias.put(SpELVariables. P_TABULARES_SIN_PLAN, sumaTabuladoresSinPlan);


        //Armar traza final agrupada
        StringBuilder finalTrace = new StringBuilder();
        traceGroups.forEach((variable, trazas) -> {
            BigDecimal sumaVariable = sumatorias.getOrDefault(variable, BigDecimal.ZERO);
        
            // Aplicar formato con separador de miles y decimales dinámicos
            String sumaFormateada = NominaConstants.FORMATO_MILES.format(sumaVariable);
        
            finalTrace.append(String.format("%s (%s)%n", variable, sumaFormateada));
            trazas.forEach(t -> finalTrace.append("  ").append(t).append("\n"));
            finalTrace.append("\n");
        });

        String trace = finalTrace.toString()
        .replaceAll("^(\\s*\\n)+", "")   // elimina saltos al inicio
        .replaceAll("(\\n\\s*)+$", "");  // elimina saltos al final

        ctx.getResultadoNomina().setTraceLog(trace);
        return new PercepcionesTotal(
                sumaPercepcionesGravablesConPlan,
                sumaSalarioConPlan,
                sumaIsssteZac,
                sumaSalarioSinPlan,
                sumaTotalPercepciones,
                conceptosPiramidales,
                sumaPercepcionesGravablesSinPlan,
                sumaTabuladoresPlan,
                sumaTabuladoresSinPlan
        );
    }

    private static PercepcionesTotal crearTotalesVacios() {
        return new PercepcionesTotal(
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                new ArrayList<>(),
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ZERO
        );
    }

    
    private static boolean aplicaPercepcionGravable(ConceptoDTO concepto) {
        boolean isrExento = Boolean.TRUE.equals(concepto.getIsrExento());
        boolean piramidal = Boolean.TRUE.equals(concepto.getPiramidal());
        boolean personalizarIsr = Boolean.TRUE.equals(concepto.getIsrPersonalizado());
        return !isrExento && !piramidal && !personalizarIsr;
    }
    //Se integran los conceptos que vienen de oficio
    private static boolean aplicaPercepcionGravableFiltroTabulador(ConceptoDTO concepto, boolean desdeTabuladorEsperado) {
        boolean isrExento = Boolean.TRUE.equals(concepto.getIsrExento());
        boolean piramidal = Boolean.TRUE.equals(concepto.getPiramidal());
        boolean personalizarIsr = Boolean.TRUE.equals(concepto.getIsrPersonalizado());
        boolean desdeTabulador = Boolean.TRUE.equals(concepto.getDesdeTabulador());
        return !isrExento && !piramidal && !personalizarIsr && (desdeTabulador == desdeTabuladorEsperado);
    }

    private static BigDecimal acumularSalario(ConceptoDTO concepto, BigDecimal monto, BigDecimal acumulado,String conceptoEstatalSueldo) {
        if (conceptoEstatalSueldo.equals(concepto.getCodigoEstatal())) {
            return acumulado.add(monto);
        }
        return acumulado;
    }


    
    private static void recolectarPiramidales(ConceptoDTO concepto, List<ConceptoDTO> piramidales) {
        if (Boolean.TRUE.equals(concepto.getPiramidal())) {
            piramidales.add(concepto);
        }
    }

    private static void appendTrace(Map<String, List<String>> map, String variable, String mensaje) {
        map.computeIfAbsent(variable, k -> new ArrayList<>()).add(mensaje);
    }

    /**
     * Agrupa las sumas acumuladas y la lista de conceptos piramidales procesados
     * al recorrer percepciones.
     */
    @Getter
    public static class PercepcionesTotal {
        public final BigDecimal sumaPercepcionesGravablesConPlan;
        public final BigDecimal sumaSalarioConPlan;
        public final BigDecimal sumaIsssteZac;
        public final BigDecimal sumaSalarioSinPlan;
        public final BigDecimal sumaTotalPercepciones;
        public final List<ConceptoDTO> conceptosPiramidales;
        public final BigDecimal sumaPercepcionesGravablesSinPlan;
        public final BigDecimal sumaTabuladoresPlan;
        public final BigDecimal sumaTabuladoresSinPlan;
        public PercepcionesTotal(BigDecimal sumaPercepcionesGravablesConPlan,
                                        BigDecimal sumaSalarioConPlan,
                                        BigDecimal sumaIsssteZac,
                                        BigDecimal sumaSalarioSinPlan,
                                        BigDecimal sumaTotalPercepciones,
                                        List<ConceptoDTO> conceptosPiramidales,
                                        BigDecimal sumaPercepcionesGravablesSinPlan,
                                        BigDecimal sumaTabuladoresPlan,
                                        BigDecimal sumaTabuladoresSinPlan
                                        ) {
            this.sumaPercepcionesGravablesConPlan = sumaPercepcionesGravablesConPlan;
            this.sumaSalarioConPlan = sumaSalarioConPlan;
            this.conceptosPiramidales = conceptosPiramidales;
            this.sumaIsssteZac = sumaIsssteZac;
            this.sumaSalarioSinPlan = sumaSalarioSinPlan;
            this.sumaTotalPercepciones = sumaTotalPercepciones;
            this.sumaPercepcionesGravablesSinPlan = sumaPercepcionesGravablesSinPlan;
            this.sumaTabuladoresPlan = sumaTabuladoresPlan;
            this.sumaTabuladoresSinPlan = sumaTabuladoresSinPlan;

        }
    }
}
