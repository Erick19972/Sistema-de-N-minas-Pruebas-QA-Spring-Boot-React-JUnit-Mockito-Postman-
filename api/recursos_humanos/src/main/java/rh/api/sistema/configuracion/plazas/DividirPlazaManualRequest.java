package rh.api.sistema.configuracion.plazas;

import java.util.List;

public class DividirPlazaManualRequest {
    private double horasTotales;
    private double presupuestoTotal;
    private List<PlazaAsignadaDTO> plazas;

    public double getHorasTotales() {
        return horasTotales;
    }

    public void setHorasTotales(double horasTotales) {
        this.horasTotales = horasTotales;
    }

    public double getPresupuestoTotal() {
        return presupuestoTotal;
    }

    public void setPresupuestoTotal(double presupuestoTotal) {
        this.presupuestoTotal = presupuestoTotal;
    }

    public List<PlazaAsignadaDTO> getPlazas() {
        return plazas;
    }

    public void setPlazas(List<PlazaAsignadaDTO> plazas) {
        this.plazas = plazas;
    }
}
