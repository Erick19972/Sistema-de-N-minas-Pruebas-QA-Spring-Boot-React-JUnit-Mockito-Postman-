package rh.api.sistema.configuracion.nomina_motor_calculo.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Component;

import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.NominaConstants;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.NominaMotorConfigIsrDTO;

@Component
public class NominaMotorIsrCalculatorService {



    public BigDecimal calcularBrutoDesdeNeto(BigDecimal netoDeseado, List<NominaMotorConfigIsrDTO> tabla) {
        // Comienza con bruto inicial igual al neto deseado (sin ISR)
        BigDecimal minBruto = netoDeseado;
        BigDecimal brutoCalculado = minBruto;
    
        // Paso 1) Encuentra un rango superior dinámicamente
        BigDecimal incremento = netoDeseado; // crece en pasos grandes al inicio
        while (true) {
            BigDecimal isr = calcularIsrParaIngreso(brutoCalculado, tabla);
            BigDecimal netoCalculado = brutoCalculado.subtract(isr);
            if (netoCalculado.compareTo(netoDeseado) >= 0) {
                break; // encontramos bruto donde neto >= netoDeseado
            }
            brutoCalculado = brutoCalculado.add(incremento);
        }
        BigDecimal maxBruto = brutoCalculado; // límite superior dinámico que garantiza neto >= netoDeseado
    
        // Paso 2) Búsqueda binaria entre minBruto y maxBruto encontrados dinámicamente
        BigDecimal tolerancia = NominaConstants.TOLERANCIA_PIRAMIDACION_ISR;
    
        while (minBruto.add(tolerancia).compareTo(maxBruto) < 0) {
            brutoCalculado = minBruto.add(maxBruto)
                .divide(BigDecimal.valueOf(2), NominaConstants.DECIMALES_CALCULO_ISR + 2, NominaConstants.REDONDEO_CALCULO_ISR);
    
            BigDecimal isr = calcularIsrParaIngreso(brutoCalculado, tabla);
            BigDecimal netoCalculado = brutoCalculado.subtract(isr);
    
            int comparacion = netoCalculado.compareTo(netoDeseado);
            if (comparacion < 0) {
                minBruto = brutoCalculado;
            } else {
                maxBruto = brutoCalculado;
            }
        }
    
        return brutoCalculado.setScale(NominaConstants.DECIMALES_CALCULO_ISR, NominaConstants.REDONDEO_CALCULO_ISR);
    }

    /**
     * Calcula el ISR correspondiente a un ingreso dado, buscando el tramo aplicable
     * en la tabla de tramos ISR configurada.
     *
     * @param ingreso Monto del ingreso sobre el cual se calculará el ISR.
     * @param tablaIsr Lista de tramos configurados para el ISR.
     * @return Monto calculado del ISR.
     * @throws IllegalArgumentException si el ingreso es nulo, la tabla es nula/vacía o el ingreso no corresponde a ningún tramo.
     */
    public BigDecimal calcularIsrParaIngreso(BigDecimal ingreso, List<NominaMotorConfigIsrDTO> tablaIsr) {
        return calcularIsrInterno(ingreso, tablaIsr, true); // lanza excepción si no encuentra tramo
    }

    /**
     * Calcula el ISR correspondiente a un ingreso dado, buscando el tramo aplicable
     * en la tabla de tramos ISR configurada.
     *
     * <p>
     * Este método evalúa el ingreso proporcionado contra los tramos definidos en la lista {@code tablaIsr}
     * para determinar el monto de impuesto sobre la renta (ISR) a aplicar. Si no se encuentra un tramo que
     * corresponda al ingreso, se retorna {@link BigDecimal#ZERO}.
     * </p>
     *
     * <p>
     * Internamente delega el cálculo a {@link #calcularIsrInterno(BigDecimal, List, boolean)} con la opción
     * de no lanzar excepción si no se encuentra un tramo aplicable.
     * </p>
     *
     * @param ingreso Monto del ingreso sobre el cual se calculará el ISR.
     * @param tablaIsr Lista de tramos configurados para el ISR.
     *
     * @return Monto del ISR calculado como {@link BigDecimal}. Si no se encuentra un tramo, se retorna {@link BigDecimal#ZERO}.
     */
    public BigDecimal calcularIsrParaIngresoFn(BigDecimal ingreso, List<NominaMotorConfigIsrDTO> tablaIsr) {
        return calcularIsrInterno(ingreso, tablaIsr, false); // retorna cero si no encuentra tramo
    }
    /**
     * Calcula el ISR correspondiente a un ingreso dado, buscando el tramo aplicable
     * en la tabla de tramos ISR configurada.
     *
     * @param ingreso Monto del ingreso sobre el c ual se calculará el ISR.
     * @param tablaIsr Lista de tramos configurados para el ISR.
     * @param lanzarExcepcionSiNoEncuentra Indica si se debe lanzar una excepción cuando el ingreso no coincide con ningún tramo.
     *        Si es {@code true}, se lanza {@link IllegalArgumentException}; si es {@code false}, se retorna {@link BigDecimal#ZERO}.
     * @return Monto calculado del ISR.
     * @throws IllegalArgumentException si el ingreso es nulo, la tabla es nula/vacía o el ingreso no corresponde a ningún tramo.
     */
    private BigDecimal calcularIsrInterno(BigDecimal ingreso, List<NominaMotorConfigIsrDTO> tablaIsr, boolean lanzarExcepcionSiNoEncuentra) {
        validarParametrosEntrada(ingreso, tablaIsr);

        // Si ingreso es cero o menor, retorna cero
        if (ingreso.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
    
        for (NominaMotorConfigIsrDTO tramo : tablaIsr) {
            if (tramo == null) {
                continue; // Ignora tramos nulos
            }
    
            if (tramoAplicaParaIngreso(tramo, ingreso)) {
                return calcularIsrEnTramo(tramo, ingreso);
            }
        }
    
        if (lanzarExcepcionSiNoEncuentra) {
            throw new IllegalArgumentException("El ingreso " + ingreso + " no se encuentra en ningún tramo configurado para la tabla ISR.");
        }
    
        return BigDecimal.ZERO;
    }


    /**
     * Valida que los parámetros de entrada para el cálculo de ISR no sean nulos o inválidos.
     *
     * @param ingreso Monto del ingreso.
     * @param tablaIsr Lista de tramos ISR configurados.
     * @throws IllegalArgumentException si el ingreso es nulo o la tabla es nula o vacía.
     */
    private void validarParametrosEntrada(BigDecimal ingreso, List<NominaMotorConfigIsrDTO> tablaIsr) {
        if (ingreso == null || tablaIsr == null || tablaIsr.isEmpty()) {
            throw new IllegalArgumentException("El ingreso y la tabla ISR no pueden ser nulos o vacíos.");
        }
    }

   /**
     * Verifica si un ingreso determinado se encuentra dentro de los límites de un tramo ISR específico.
     *
     * @param tramo Tramo ISR a evaluar.
     * @param ingreso Monto del ingreso.
     * @return true si el ingreso se encuentra dentro de los límites del tramo, false en caso contrario.
     */
    private boolean tramoAplicaParaIngreso(NominaMotorConfigIsrDTO tramo, BigDecimal ingreso) {
        if (ingreso == null || tramo == null 
                || tramo.getLimiteInferior() == null 
                || tramo.getLimiteSuperior() == null) {
            return false;
        }
        return ingreso.compareTo(tramo.getLimiteInferior()) >= 0
            && ingreso.compareTo(tramo.getLimiteSuperior()) <= 0;
    }

    /**
     * Calcula el ISR aplicando la cuota fija y el porcentaje excedente del tramo correspondiente,
     * redondeando el resultado con los decimales definidos en {@link #DECIMALES_CALCULO}.
     *
     * @param tramo Tramo ISR aplicable.
     * @param ingreso Monto del ingreso.
     * @return Monto del ISR calculado.
     * @throws IllegalArgumentException si algún parámetro necesario para el cálculo es nulo.
     */
    private BigDecimal calcularIsrEnTramo(NominaMotorConfigIsrDTO tramo, BigDecimal ingreso) {
        if (ingreso == null || tramo == null
                || tramo.getLimiteInferior() == null
                || tramo.getCuotaFija() == null
                || tramo.getPorcentaje() == null) {
            throw new IllegalArgumentException("Parámetros insuficientes para calcular el ISR.");
        }
    
        BigDecimal excedente = ingreso.subtract(tramo.getLimiteInferior());
        BigDecimal porcentajeDecimal = tramo.getPorcentaje()
                .divide(BigDecimal.valueOf(100), 10, NominaConstants.REDONDEO_CALCULO_ISR);
    
        return tramo.getCuotaFija()
                .add(excedente.multiply(porcentajeDecimal))
                .setScale(NominaConstants.DECIMALES_CALCULO_ISR, NominaConstants.REDONDEO_CALCULO_ISR);
    }


    /**
	 * Calcula el monto bruto adicional requerido (piramidación quincenal) para alcanzar 
	 * un neto deseado, considerando las diferencias de ISR entre percepciones con plan 
	 * y sin plan.
	 *
	 * <p>El algoritmo funciona en dos fases:</p>
	 * <ol>
	 *   <li><b>Expansión inicial:</b> Se incrementa el monto bruto de forma progresiva 
	 *       hasta encontrar un valor tal que el neto calculado sea mayor o igual al neto deseado.</li>
	 *   <li><b>Búsqueda binaria:</b> Una vez identificado un rango válido 
	 *       {@code [minBruto, maxBruto]}, se aplica búsqueda binaria para refinar el valor
	 *       hasta alcanzar la tolerancia definida en 
	 *       {@link NominaConstants#TOLERANCIA_PIRAMIDACION_ISR}.</li>
	 * </ol>
	 *
	 * <p>La piramidación es necesaria cuando la adición de un concepto modifica el ISR 
	 * retenido y, por lo tanto, afecta el neto recibido. Este método permite ajustar 
	 * el monto bruto de dicho concepto para que el neto final coincida con el esperado.</p>
	 *
	 * @param netoDeseado            Monto neto que se desea alcanzar tras aplicar el concepto y el ISR.
	 * @param montoInicialConcepto   Monto inicial del concepto a piramidar (puede ser {@code null}).
	 * @param percepcionesConPlan    Percepciones gravables quincenales con plan.
	 * @param isrConPlan             ISR quincenal calculado con plan.
	 * @param percepcionesSinPlan    Percepciones gravables quincenales sin plan.
	 * @param isrSinPlan             ISR quincenal calculado sin plan.
	 * @param tablaIsr               Tabla de tramos ISR aplicable (mensual).
	 * @return El monto bruto adicional requerido para lograr el neto deseado, ajustado
	 *         a la precisión definida en {@link NominaConstants#DECIMALES_CALCULO_ISR}.
	 */
    public BigDecimal calcularPiramidacionQuincenalFn(
            BigDecimal netoDeseado,
            BigDecimal montoInicialConcepto,
            BigDecimal percepcionesConPlan,
            BigDecimal isrConPlan,
            BigDecimal percepcionesSinPlan,
            BigDecimal isrSinPlan,
            List<NominaMotorConfigIsrDTO> tablaIsr) {
        // Paso 0: Inicialización
        BigDecimal montoBrutoActual = montoInicialConcepto != null ? montoInicialConcepto : BigDecimal.ZERO;
        BigDecimal incremento = netoDeseado; // Paso grande inicial para expansión
        BigDecimal netoCalculado;

        // Paso 1: Encuentra un rango superior (maxBruto) dinámicamente
        while (true) {
            BigDecimal isrSinPlanConConcepto = calcularIsrQuincenal(percepcionesSinPlan.add(montoBrutoActual),
                    tablaIsr);

            BigDecimal diffIsr = isrSinPlanConConcepto.subtract(isrSinPlan);

            netoCalculado = percepcionesConPlan.subtract(isrConPlan).add(montoBrutoActual).subtract(diffIsr);

            if (netoCalculado.compareTo(netoDeseado) >= 0) {
                break;
            }

            montoBrutoActual = montoBrutoActual.add(incremento); // Aumenta bruto hasta superar el neto deseado
        }

        BigDecimal maxBruto = montoBrutoActual;
        BigDecimal minBruto = montoInicialConcepto != null ? montoInicialConcepto : BigDecimal.ZERO;

        // Paso 2: Búsqueda binaria entre minBruto y maxBruto
        BigDecimal tolerancia = NominaConstants.TOLERANCIA_PIRAMIDACION_ISR;
        BigDecimal brutoCalculado = BigDecimal.ZERO;

        while (minBruto.add(tolerancia).compareTo(maxBruto) < 0) {
            brutoCalculado = minBruto.add(maxBruto).divide(NominaConstants.DOS,
                    NominaConstants.DECIMALES_CALCULO_ISR + 2, NominaConstants.REDONDEO_CALCULO_ISR);

            BigDecimal isrSinPlanConConcepto = calcularIsrQuincenal(percepcionesSinPlan.add(brutoCalculado), tablaIsr);
            BigDecimal diffIsr = isrSinPlanConConcepto.subtract(isrSinPlan);

            netoCalculado = percepcionesConPlan.subtract(isrConPlan).add(brutoCalculado).subtract(diffIsr);

            int comparacion = netoCalculado.compareTo(netoDeseado);
            if (comparacion < 0) {
                minBruto = brutoCalculado;
            } else {
                maxBruto = brutoCalculado;
            }
        }

        return brutoCalculado.setScale(NominaConstants.DECIMALES_CALCULO_ISR, NominaConstants.REDONDEO_CALCULO_ISR);
    }

    	/**
	 * Calcula el ISR correspondiente a un ingreso quincenal.
	 *
	 * <p>El cálculo se realiza en dos pasos:</p>
	 * <ol>
	 *   <li>El ingreso quincenal se convierte a ingreso mensual multiplicándolo por 2.</li>
	 *   <li>Se calcula el ISR mensual con base en la tabla ISR proporcionada y
	 *       después se divide entre 2 para obtener el ISR quincenal.</li>
	 * </ol>
	 *
	 * <p>Este método es útil cuando la tabla de ISR está definida en términos mensuales
	 * y se requiere obtener el valor equivalente para un ingreso quincenal.</p>
	 *
	 * @param ingresoQuincenal Ingreso bruto quincenal que se desea evaluar.
	 * @param tablaIsr         Tabla de tramos ISR aplicable (mensual).
	 * @return El ISR calculado para el ingreso quincenal, ajustado con la precisión
	 *         definida en {@link NominaConstants#DECIMALES_CALCULO_ISR}.
	 */
	private BigDecimal calcularIsrQuincenal(BigDecimal ingresoQuincenal,List<NominaMotorConfigIsrDTO> tablaIsr) {
		
		BigDecimal ingresoMensual = ingresoQuincenal
				.multiply(NominaConstants.DOS);

		BigDecimal isrMensual = calcularIsrParaIngreso(ingresoMensual,tablaIsr);
		
		BigDecimal isrQuincenal = isrMensual.divide(NominaConstants.DOS);
		return isrQuincenal;
	}

  /**
    * Calcula de manera iterativa el importe bruto adicional necesario para cubrir el ISR
    * generado por una percepción específica (por ejemplo, prima vacacional), de forma que
    * el ingreso neto del trabajador se mantenga constante.
    * <p>
    * Este proceso es conocido como "piramidación", y se utiliza para calcular cuánto debe
    * incrementarse el bruto de una percepción para compensar el ISR adicional que genera.
    * Utiliza una técnica de refinamiento iterativo (similar a búsqueda binaria) con una tolerancia
    * mínima para alcanzar un ISR deseado.
    * </p>
    *
    * @param ingresoGravadoBaseMensual El ingreso gravado mensual base sin incluir la percepción a piramidar.
    * @param importeBrutoInicial       El importe bruto inicial de la percepción (sin ISR piramidado).
    * @param importeExento             El monto exento de la percepción (ej. parte exenta de prima vacacional).
    * @param diasPrestacionConcepto   Días asociados a la percepción (por ejemplo, días de prima vacacional).
    * @param factorMensualizacion     Factor utilizado para convertir la percepción a base mensual.
    * @param isrBaseMensual           El ISR mensual calculado antes de incluir la percepción a piramidar.
    * @param tablaIsr                 Tabla de ISR aplicable (límites, tasas y cuotas fijas).
    * @return El monto de ISR adicional que debe considerarse para lograr que el neto deseado se mantenga constante.
    */
    public BigDecimal calcularPiramidacionIterativa(BigDecimal ingresoGravadoBaseMensual,
	        BigDecimal importeBrutoInicial,
	        BigDecimal importeExento,
	        BigDecimal diasPrestacionConcepto,
	        BigDecimal factorMensualizacion,
	        BigDecimal isrBaseMensual,
	        List<NominaMotorConfigIsrDTO> tablaIsr) {
		
	    BigDecimal diff;
	    BigDecimal isrPiramidacionComparacion;
	    final BigDecimal TOLERANCIA = new BigDecimal("0.01"); // Ajustable según escala final (centavos)

	    int iteraciones = 0;
	    final int MAX_ITERACIONES = 100;// Para evitar bucles infinitos

        // Primera piramidación sobre el importe actual
        BigDecimal isrPiramidacion = calcularIsrConceptoPiramidable(
                ingresoGravadoBaseMensual,
                importeBrutoInicial,
                importeExento,
                diasPrestacionConcepto,
                factorMensualizacion,
                isrBaseMensual,
                tablaIsr
        );

        // Monto acumulado (lo que realmente le costaría al patrón)
        BigDecimal bonoAcumulado = importeBrutoInicial.add(isrPiramidacion);
        while (true) {

            // ISR ahora sobre el bono acumulado
            isrPiramidacionComparacion = calcularIsrConceptoPiramidable(
                    ingresoGravadoBaseMensual,
                    bonoAcumulado,
                    importeExento,
                    diasPrestacionConcepto,
                    factorMensualizacion,
                    isrBaseMensual,
                    tablaIsr
            );

            // Se vuelve a construir el bono total
            BigDecimal nuevoBonoAcumulado = importeBrutoInicial.add(isrPiramidacionComparacion);

            // Diferencia entre bono anterior y el nuevo (buscando estabilidad)
            diff = bonoAcumulado.subtract(nuevoBonoAcumulado);
            bonoAcumulado = nuevoBonoAcumulado;

            iteraciones++;

            if (diff.abs().compareTo(TOLERANCIA) <= 0 || iteraciones >= MAX_ITERACIONES) {
            	 break; // salimos
            }
        }

	    return isrPiramidacionComparacion;
	}
	
    /**
     * Calcula el ISR adicional generado exclusivamente por una percepción piramidable
     * (por ejemplo, una prima vacacional o bono que debe compensar su propio ISR).
     * <p>
     * El cálculo considera el ingreso gravado mensual base y determina el impacto del
     * nuevo ingreso (bruto - exento) sobre la tabla de ISR. La diferencia entre el nuevo ISR total
     * y el ISR base se interpreta como el ISR atribuible a la percepción piramidable.
     * </p>
     *
     * @param ingresoGravadoBaseMensual El ingreso gravado mensual previo a la percepción piramidable.
     * @param importeBruto              El importe bruto total de la percepción a evaluar.
     * @param importeExento             El importe exento de dicha percepción (según LISR).
     * @param diasPrestacionConcepto   Número de días asociados a la percepción (por ejemplo, días de vacaciones).
     * @param factorMensualizacion     Factor para mensualizar la percepción (puede derivarse de días/30).
     * @param isrBaseMensual           El ISR previamente calculado sin la percepción piramidable.
     * @param tablaIsr                 Lista con la tabla ISR aplicable (límites inferiores, tasas, cuotas fijas).
     * @return El ISR adicional causado por la percepción piramidable.
     */
    private  BigDecimal calcularIsrConceptoPiramidable(BigDecimal ingresoGravadoBaseMensual,
            BigDecimal importeBruto,
            BigDecimal importeExento,
            BigDecimal diasPrestacionConcepto,
            BigDecimal factorMensualizacion,
            BigDecimal isrBaseMensual,
            List<NominaMotorConfigIsrDTO> tablaIsr) {

        // Calcular gravado del concepto. Si no hay gravable, no hay ISR.
        BigDecimal importeGravadoConcepto = importeBruto.subtract(importeExento);
        if (importeGravadoConcepto.signum() <= 0) {
            return BigDecimal.ZERO;
        }

        // Mensualizar el concepto
        BigDecimal importeMensualizadoConcepto = importeGravadoConcepto
                .divide(diasPrestacionConcepto, NominaConstants.DECIMALES_MAXIMO_DIVISION_SIN_REDONDEAR,
                        NominaConstants.REDONDEO_CALCULO_ISR)
                .multiply(factorMensualizacion);

        // ISR sobre el ingreso total con el concepto integrado
        BigDecimal ingresoMensualConConcepto = ingresoGravadoBaseMensual.add(importeMensualizadoConcepto);

        BigDecimal isrTotalMensual = calcularIsrParaIngreso(
                ingresoMensualConConcepto,
                tablaIsr);

        // Incremento de ISR
        BigDecimal isrAdicional = isrTotalMensual.subtract(isrBaseMensual);

        // Tasa marginal * monto gravado del concepto = ISR real sobre el concepto
        return isrAdicional
                .divide(importeMensualizadoConcepto, NominaConstants.DECIMALES_MAXIMO_DIVISION_SIN_REDONDEAR,
                        NominaConstants.REDONDEO_CALCULO_ISR)
                .multiply(importeGravadoConcepto);

    }
}
