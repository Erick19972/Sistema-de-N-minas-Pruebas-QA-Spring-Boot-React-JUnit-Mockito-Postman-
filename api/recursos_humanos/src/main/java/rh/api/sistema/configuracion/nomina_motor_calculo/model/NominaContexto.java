package rh.api.sistema.configuracion.nomina_motor_calculo.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.springframework.util.StopWatch;

import lombok.Data;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoEmpleadoPlaza;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.ConceptoDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.NominaMotorTipoTabuladorDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.PlazaEmpleadoPuestoDTO;


@Data
public class NominaContexto {

    public NominaContexto(){
        this.addPercepciones(new ArrayList<>());
        this.addDeducciones(new ArrayList<>());
        this.addPercepcionPiramidalMensual(new ArrayList<>());
        this.addPercepcionesSinPlan(new ArrayList<>());
        this.addPercepcionesNoVisiblesRecibo(new ArrayList<>());
        this.addPercepcionIsrPersonalizado(new ArrayList<>());
    }
    private Long idEmpleado;
    private PlazaEmpleadoPuestoDTO plaza;

    private BigDecimal isrConPlan;


    private BigDecimal isrPiramidado;
    private StopWatch stopWatch;
    private boolean reprocesamiento;
    private TipoEmpleadoPlaza tipoEmpleadoPlaza;
    private NominaMotorTipoTabuladorDTO tabulador;
    private ResultadoNomina resultadoNomina = new ResultadoNomina();

    public void addPercepcionIsrPersonalizado(ConceptoDTO concepto) {
        resultadoNomina.getPercepcionesIsrPersonalizado().add(concepto);
        
    }
    
    public void addPercepcionIsrPersonalizado(List<ConceptoDTO> percepciones) {
        resultadoNomina.getPercepcionesIsrPersonalizado().addAll(percepciones);
        
    }
    public void addPercepcionNoVisiblesRecibo(ConceptoDTO concepto) {
        resultadoNomina.getPercepcionesNoVisiblesRecibo().add(concepto);
        
    }
    
    public void addPercepcionesNoVisiblesRecibo(List<ConceptoDTO> percepciones) {
        resultadoNomina.getPercepcionesNoVisiblesRecibo().addAll(percepciones);
        
    }

    public void addPercepcionesSinPlan(List<ConceptoDTO> percepciones) {
        resultadoNomina.getPercepcionesSinPlan().addAll(percepciones);
    }

    public void addPercepciones(List<ConceptoDTO> percepciones) {
        resultadoNomina.getPercepciones().addAll(percepciones);
    }

    public void addDeducciones(List<ConceptoDTO> deducciones) {
        resultadoNomina.getDeducciones().addAll(deducciones);
    }

    public void addPercepcion(ConceptoDTO concepto) {
        resultadoNomina.getPercepciones().add(concepto);
    }

    public void addPercepcionPiramidalMensual(ConceptoDTO concepto) {
        resultadoNomina.getPercepcionesPiramidalMensual().add(concepto);
    }

    public void addPercepcionPiramidalMensual(List<ConceptoDTO> percepciones) {
        resultadoNomina.getPercepcionesPiramidalMensual().addAll(percepciones);
    }

    public void addDeduccion(ConceptoDTO concepto) {
        resultadoNomina.getDeducciones().add(concepto);
    }

    public void agregarPercepcionesPiramidalesMensuales() {
        /**
         * Agrega a la lista principal de percepciones todos los conceptos
         * piramidales correspondientes al cálculo mensual.
         *
         * @implNote Se valida que la lista de percepciones piramidales no sea nula
         *           ni esté vacía antes de añadirla.
         */
        if (resultadoNomina.getPercepcionesPiramidalMensual() != null && !resultadoNomina.getPercepcionesPiramidalMensual().isEmpty()) {
            addPercepciones(resultadoNomina.getPercepcionesPiramidalMensual());
        }
    }

    public void ajustarIsrPercepcionesPiramidales(String codigoEstatalIsr) {
        if ( isrPiramidado !=null) {
            ConceptoDTO isr = buscarConceptoPorClaveEstatal(resultadoNomina.getDeducciones(),codigoEstatalIsr);
            isr.setMonto(isrPiramidado);
        }
    }

    // Calcular bruto (total percepciones)
    public void calcularBruto() {


        resultadoNomina.setTotalPercepciones(
            resultadoNomina.getPercepciones().stream()
                // 1. Extraemos el monto de cada ConceptoDTO
                .map(ConceptoDTO::getMonto)
                // 2. Descartamos posibles null
                .filter(Objects::nonNull)
                // 3. Reducimos (sumamos) sobre BigDecimal.ZERO
                .reduce(BigDecimal.ZERO, BigDecimal::add)
        );
    }

    // Calcular total deducciones
    public void calcularDeduccionesTotales() {
        resultadoNomina.setTotalDeducciones(
            resultadoNomina.getDeducciones().stream()
                // 1. Extraemos el monto de cada ConceptoDTO
                .map(ConceptoDTO::getMonto)
                // 2. Descartamos posibles null
                .filter(Objects::nonNull)
                // 3. Reducimos (sumamos) sobre BigDecimal.ZERO
                .reduce(BigDecimal.ZERO, BigDecimal::add)
        );
    }

    // Calcular neto a pagar
    public void calcularNeto() {
        resultadoNomina.setNeto(
            resultadoNomina.getTotalPercepciones()
                .subtract(resultadoNomina.getTotalDeducciones())
        );
    }

    public ConceptoDTO buscarConceptoPorClaveEstatal(List<ConceptoDTO> conceptos, String codigoEstatal) {
        for (int i = 0, n = conceptos.size(); i < n; i++) {
            ConceptoDTO c = conceptos.get(i);
            // usa primitivo si es posible para evitar boxing
            if (c.getCodigoEstatal() == codigoEstatal) {
                return c;
            }
        }
        return null;
    }

}
