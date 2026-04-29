package rh.api.sistema.configuracion.periodo;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rh.core.persistence.model.PeriodosEntity;
import rh.core.persistence.repository.PeriodoRepository;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Optional;

@Service
public class PeriodoService {

    @Autowired
    private PeriodoRepository periodoRepository;

    // Acepta YYYYPP o YYYY-PP; PP ∈ [01..24]
    @Value("${sistema.periodo-inicial:202501}")
    private String periodoInicial;

    public Optional<PeriodosEntity> consultarUltimoInsertado() {
        return periodoRepository.findTopByOrderByIdDesc();
    }

    @Transactional
    public PeriodosEntity avanzarPeriodo(String usuarioCambio) {
        String siguienteCodigo;
        Optional<PeriodosEntity> ultimo = periodoRepository.findTopByOrderByIdDesc();

        if (ultimo.isEmpty()) {
            // Primera vez: normaliza lo que venga del properties (YYYYPP o YYYY-PP)
            siguienteCodigo = normalizarPeriodo(periodoInicial);
        } else {
            siguienteCodigo = siguienteDe(ultimo.get().getPeriodo());
        }

        LocalDate[] rango = calcularRangoFechas(siguienteCodigo);

        periodoRepository.clearActual();

        PeriodosEntity nuevo = new PeriodosEntity();
        nuevo.setPeriodo(siguienteCodigo);
        nuevo.setFechaInicio(rango[0]);
        nuevo.setFechaFin(rango[1]);
        nuevo.setFechaCambio(LocalDate.now());
        nuevo.setUsuarioCambio(usuarioCambio != null ? usuarioCambio : "sistema");
        nuevo.setIsActual(true);

        return periodoRepository.save(nuevo);
    }

    String siguienteDe(String codigo) {
        String norm = normalizarPeriodo(codigo);
        int yyyy = Integer.parseInt(norm.substring(0, 4));
        int pp   = Integer.parseInt(norm.substring(4, 6));
        if (pp == 24) return (yyyy + 1) + "01";
        int siguiente = pp + 1;
        return String.format("%d%02d", yyyy, siguiente);
    }

    LocalDate[] calcularRangoFechas(String codigo) {
        String norm = normalizarPeriodo(codigo);
        int yyyy = Integer.parseInt(norm.substring(0, 4));
        int pp   = Integer.parseInt(norm.substring(4, 6));

        int mes = (pp + 1) / 2;
        boolean primeraQuincena = (pp % 2 == 1);

        YearMonth ym = YearMonth.of(yyyy, mes);
        LocalDate inicio = primeraQuincena ? ym.atDay(1) : ym.atDay(15);
        LocalDate fin    = primeraQuincena ? ym.atDay(14) : ym.atEndOfMonth();
        return new LocalDate[]{inicio, fin};
    }

    /**
     * Acepta "YYYYPP" o "YYYY-PP" y regresa "YYYYPP".
     * Valida que PP esté entre 01 y 24.
     */
    String normalizarPeriodo(String raw) {
        if (raw == null) {
            throw new IllegalArgumentException("El periodo inicial no puede ser nulo.");
        }
        String trimmed = raw.trim();
        if (!trimmed.matches("\\d{4}-?\\d{2}")) {
            throw new IllegalArgumentException(
                    "Formato de periodo inválido (usa YYYYPP o YYYY-PP, PP=01..24). Recibido: " + raw
            );
        }
        String norm = trimmed.replace("-", "");
        String yyyy = norm.substring(0, 4);
        String pp   = norm.substring(4, 6);
        int ppVal = Integer.parseInt(pp);
        if (ppVal < 1 || ppVal > 24) {
            throw new IllegalArgumentException(
                    "El número de periodo (PP) debe estar entre 01 y 24. Recibido: " + pp
            );
        }
        return yyyy + String.format("%02d", ppVal);
    }
}
