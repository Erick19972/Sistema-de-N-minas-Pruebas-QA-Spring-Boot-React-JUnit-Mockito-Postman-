package rh.api.sistema.configuracion.nomina_motor_calculo.procesador;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import rh.api.sistema.configuracion.nomina_motor_calculo.model.NominaContexto;
import rh.api.sistema.configuracion.nomina_motor_calculo.model.ParametrosGlobalesNomina;

@Service
public class NominaTotalesService {

    private static final Logger LOGGER = LoggerFactory.getLogger(NominaTotalesService.class);

    public void _consolidarTotales(NominaContexto ctx,ParametrosGlobalesNomina parametros) {//TODO ELIMINAR
        LOGGER.debug("Inicio de consolidación de totales por empleado.");
        String codigoEstalalIsr = parametros.getDeduccionIsr().getCodigoEstatal();
        ctx.agregarPercepcionesPiramidalesMensuales();
        ctx.ajustarIsrPercepcionesPiramidales(codigoEstalalIsr);
        ctx.calcularBruto();
        ctx.calcularDeduccionesTotales();
        ctx.calcularNeto();

        LOGGER.debug("Consolidación de totales completada.");
    }

    public void consolidarTotales(NominaContexto ctx,ParametrosGlobalesNomina parametros) {
        LOGGER.debug("Inicio de consolidación de totales por empleado.");

        ctx.calcularBruto();
        ctx.calcularDeduccionesTotales();
        ctx.calcularNeto();

        LOGGER.debug("Consolidación de totales completada.");
    }

}