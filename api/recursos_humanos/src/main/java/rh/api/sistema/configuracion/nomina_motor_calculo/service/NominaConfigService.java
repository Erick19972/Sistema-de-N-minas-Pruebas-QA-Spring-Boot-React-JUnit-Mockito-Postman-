package rh.api.sistema.configuracion.nomina_motor_calculo.service;


import java.math.BigDecimal;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.util.StopWatch;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.NominaConstants;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoConcepto;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoNomina;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoTablaIsr;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.ConceptoDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.NominaMotorConfigIsrDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.model.ParametrosGlobalesNomina;
import rh.api.sistema.configuracion.nomina_motor_calculo.util.ParametroNominaConverter;


@Service
@RequiredArgsConstructor
@Slf4j
public class NominaConfigService {

    private final NominaMotorConfigIsrService nominaMotorConfigIsrService;
    
    private final NominaMotorPercepcionService nominaMotorPercepcionService;

    private final NominaMotorParametroService nominaMotorParametroService;

    

    /**
     * Obtiene los parámetros globales para un año fiscal específico.
     * @param anioFiscal año fiscal que se requiere procesar.
     * @return parámetros globales cargados desde la base de datos.
     */
    public ParametrosGlobalesNomina getGlobalParameters(Integer quincena,TipoNomina tipoNomina, StopWatch stopWatch) {
        int anioFiscal = quincena / 100;

        List<ConceptoDTO> conceptos = ejecutarConCronometro(stopWatch, "Recuperar Conceptos cargados",
            () -> nominaMotorPercepcionService.findAllWithRegla(quincena));
    
        List<NominaMotorConfigIsrDTO> configIsrAnual = ejecutarConCronometro(stopWatch, "Recuperar Config ISR Anual cargada",
            () -> nominaMotorConfigIsrService.getIsrTableForCalculation(anioFiscal, TipoTablaIsr.ANUAL));
    
        List<NominaMotorConfigIsrDTO> configIsrMensual = ejecutarConCronometro(stopWatch, "Recuperar Config ISR Mensual cargada",
            () -> nominaMotorConfigIsrService.getIsrTableForCalculation(anioFiscal, TipoTablaIsr.MENSUAL));
    
        var listParametrosDTO = ejecutarConCronometro(stopWatch, "Recuperar Parámetros globales",
            () -> nominaMotorParametroService.findByQuincena(quincena));
    
        Map<String, Object> parametros = ParametroNominaConverter.convertirListaAMap(listParametrosDTO);
        
        validarParametrosObligatorios(parametros, NominaConstants.PARAMETROS_OBLIGATORIOS);

        Object objSubsidio = parametros.get(NominaConstants.LIMITE_PERCEPCEPCIONES_GRAVABLES_MENSUAL_SUBSIDIO_EMPLEO);
        BigDecimal limitePercepcionesGravablesMensualSubsidioEmpleo = objSubsidio != null ? (BigDecimal) objSubsidio : BigDecimal.ZERO;


        Object objMontoSubsidioEmpleo = parametros.get(NominaConstants.MONTO_SUBSIDIO_EMPLEO);
        BigDecimal montoSubsidioEmpleo = objMontoSubsidioEmpleo != null ? (BigDecimal) objMontoSubsidioEmpleo : BigDecimal.ZERO;

        Object objMontoUmaDiaria= parametros.get(NominaConstants.MONTO_UMA_DIARIA);
        BigDecimal montoUmaDiaria = objMontoUmaDiaria != null ? (BigDecimal) objMontoUmaDiaria : BigDecimal.ZERO;
        
        Object objSalarioMinimoDiario= parametros.get(NominaConstants.MONTO_UMA_DIARIA);
        BigDecimal montoSalarioMinimo = objSalarioMinimoDiario != null ? (BigDecimal) objSalarioMinimoDiario : BigDecimal.ZERO;

        Object objPorcentajeIsssteZac = parametros.get(NominaConstants.DEFAULT_PORCENTAJE_CONCEPTO_ESTATAL_DEDUCCION_ISSSTEZAC);
        BigDecimal porcentajeIsssteZac= objPorcentajeIsssteZac != null ? (BigDecimal) objPorcentajeIsssteZac : BigDecimal.ZERO;

        
        
        @SuppressWarnings("unchecked")
        Set<String> nominaOrdinariaBasePConceptosNoVisible = (Set<String>) parametros.getOrDefault(
            NominaConstants.NOMINA_ORDINARIA_BASE_P_CONCEPTOS_NO_VISIBLE,
            Collections.emptySet()
        );
        
        // Recupera el Set<String> desde parametros
        @SuppressWarnings("unchecked")
        Set<String> claves = (Set<String>) parametros.getOrDefault(
                NominaConstants.NOMINA_ORDINARIA_BASE_CONCEPTOS_POST_ISR,
                Collections.emptySet());

        List<ConceptoDTO> lstConceptosPostIsrEmpleadoBase = obtenerConceptosPostIsr(claves, conceptos);

        var conceptoParametrizado = extraerConceptosGlobales(conceptos,parametros,nominaOrdinariaBasePConceptosNoVisible, stopWatch);
        var conceptosGlobales   = conceptoParametrizado.percepcionesGlobales();
        var conceptosNoVisibles = conceptoParametrizado.noVisiblesPercepciones();

        return new ParametrosGlobalesNomina(
            conceptos,
            configIsrAnual,
            configIsrMensual,
            conceptosGlobales.get("isr"),
            quincena,
            tipoNomina,
            parametros.get(NominaConstants.CONCEPTO_ESTATAL_PERCEPCION_SUELDO).toString(),
            limitePercepcionesGravablesMensualSubsidioEmpleo,
            montoSubsidioEmpleo,
            montoUmaDiaria,
            montoSalarioMinimo,
            new LinkedHashSet<>(conceptosNoVisibles.values()),
            porcentajeIsssteZac,
            lstConceptosPostIsrEmpleadoBase
            );
    }

    public List<ConceptoDTO> obtenerConceptosPostIsr(Set<String> claves,
            Collection<ConceptoDTO> todosConceptos) {

        if (claves.isEmpty()) {
            return Collections.emptyList();
        }

        // Indexar conceptos por TipoConcepto + codigoEstatal (sin prefijo)
        Map<String, ConceptoDTO> indexadoPorTipoYCodigo = todosConceptos.stream()
        .filter(Objects::nonNull)
        .filter(c -> c.getCodigoEstatal() != null && c.getTipoConcepto() != null)
        .collect(Collectors.toMap(
                c -> c.getTipoConcepto().getCodigo() + "|" + c.getCodigoEstatal(),
                c -> c,
                (c1, c2) -> c1.getId() > c2.getId() ? c1 : c2
        ));

        // Armar lista preservando el orden de las claves y evitando duplicados
        List<ConceptoDTO> resultado = new ArrayList<>();

        for (String clave : claves) {
            if (clave == null || clave.length() < 2) continue;
    
            String prefijo = clave.substring(0, 1).toUpperCase();
            String codigo = clave.substring(1);
            TipoConcepto tipo = TipoConcepto.fromCodigo(prefijo);
    
            String claveIndexada = tipo.getCodigo() + "|" + codigo;
    
            ConceptoDTO dto = indexadoPorTipoYCodigo.get(claveIndexada);
            if (dto != null) {
                resultado.add(dto);
            }
        }
        return resultado;
    }

    private void validarParametrosObligatorios(Map<String, Object> parametros, List<String> clavesRequeridas) {
        List<String> faltantes = clavesRequeridas.stream()
                .filter(clave -> !parametros.containsKey(clave) || parametros.get(clave) == null)
                .toList();
        if (!faltantes.isEmpty()) {
            log.warn("Faltan parámetros obligatorios: {}", String.join(", ", faltantes));
            throw new IllegalStateException("Faltan parámetros obligatorios: " + String.join(", ", faltantes));
        }
    }

    private ConceptoParametrizado extraerConceptosGlobales(List<ConceptoDTO> conceptos,
        Map<String, Object> parametros ,
        Set<String> noVisiblesCfg,
        StopWatch stopWatch) {
        stopWatch.start("Identificar conceptos globales");
        Map<String, ConceptoDTO> globales = new HashMap<>();
        Map<String, ConceptoDTO> noVisiblesPercepciones = new HashMap<>();
        Map<String, ConceptoDTO> noVisiblesDeducciones= new HashMap<>();
        if (conceptos != null && !conceptos.isEmpty()) {
            String codIsr         = asString(parametros.get(NominaConstants.CONCEPTO_ESTATAL_DEDUCCION_ISR));

            for (ConceptoDTO concepto : conceptos) {
                String codigo = concepto.getCodigoEstatal();
                reemplazarSiIdMayor(globales, "isr", codigo,  codIsr, concepto);

                // No visibles parametrizados (solo si NO se muestran en recibo)
                boolean esVisibleEnRecibo = Boolean.TRUE.equals(concepto.getVisibleRecibo());
                boolean esPercepcion = TipoConcepto.PERCEPCION.equals(concepto.getTipoConcepto());
                if(!esVisibleEnRecibo && esPercepcion && noVisiblesCfg.contains(codigo)){
                    reemplazarSiIdMayor(noVisiblesPercepciones, codigo, codigo, codigo, concepto);
                }else if(!esVisibleEnRecibo && !esPercepcion && noVisiblesCfg.contains(codigo)){
                    reemplazarSiIdMayor(noVisiblesDeducciones, codigo, codigo, codigo, concepto);
                }
            }
        }
        stopWatch.stop();
        return new ConceptoParametrizado(globales, noVisiblesPercepciones,noVisiblesDeducciones);
    }
    private <T> T ejecutarConCronometro(StopWatch stopWatch, String nombreTarea, Supplier<T> tarea) {
        stopWatch.start(nombreTarea);
        T resultado = tarea.get();
        stopWatch.stop();
        return resultado;
    }

    private void reemplazarSiIdMayor(Map<String, ConceptoDTO> mapa, String clave, String codigoActual, String codigoEsperado, ConceptoDTO concepto) {
        if (codigoEsperado.equals(codigoActual)) {
            ConceptoDTO actual = mapa.get(clave);
            if (actual == null || concepto.getId() > actual.getId()) {
                mapa.put(clave, concepto);
            }
        }
    }
    private static String asString(Object o) {
        return o == null ? null : o.toString();
    }

    private record ConceptoParametrizado(
        Map<String, ConceptoDTO> percepcionesGlobales,
        Map<String, ConceptoDTO> noVisiblesPercepciones,
        Map<String, ConceptoDTO> noVisiblesDeducciones
    ) {}
}
