package rh.api.sistema.configuracion.nomina_motor_calculo.procesador;

import java.util.Objects;

import org.springframework.stereotype.Service;

import rh.api.sistema.configuracion.nomina_motor_calculo.model.NominaContexto;

@Service
public class NominaValidacionService {
        public void validarContexto(NominaContexto ctx) {
        Objects.requireNonNull(ctx, "El contexto no puede ser null");
        Objects.requireNonNull(ctx.getPlaza(), "La plaza es requerida");
        Objects.requireNonNull(ctx.getResultadoNomina().getPercepciones(), "Las percepciones son requeridas");
    }
}
