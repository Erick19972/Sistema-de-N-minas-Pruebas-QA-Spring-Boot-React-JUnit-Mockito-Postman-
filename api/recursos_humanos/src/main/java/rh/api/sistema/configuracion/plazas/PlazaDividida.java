package rh.api.sistema.configuracion.plazas;

import java.time.LocalDateTime;

public class PlazaDividida {
    private double horas;
    private double presupuesto;
    private LocalDateTime fechaCreacion;

    public PlazaDividida(double horas, double presupuesto, LocalDateTime fechaCreacion) {
        this.horas = horas;
        this.presupuesto = presupuesto;
        this.fechaCreacion = fechaCreacion;
    }

    public double getHoras() {
        return horas;
    }

    public double getPresupuesto() {
        return presupuesto;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    @Override
    public String toString() {
        return "PlazaDividida{" +
                "horas=" + horas +
                ", presupuesto=" + presupuesto +
                ", fechaCreacion=" + fechaCreacion +
                '}';
    }
}
