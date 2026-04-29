package rh.api.sistema.configuracion.nomina_motor_utilerias.dtos;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class ResultadoCarga {
    private int totalRegistros = 0;
    private int exitosos = 0;
    private int conError = 0;
    private boolean error = false;
    private String mensaje = "Procesando...";
    private List<String> errores = new ArrayList<>();

    public void agregarError(String error) {
        this.errores.add(error);
        this.conError++;
    }

    public void incrementarExitosos() {
        this.exitosos++;
    }

    public void incrementarTotal() {
        this.totalRegistros++;
    }

    public void finalizarExitosamente() {
        this.error = false;
        this.mensaje = "Procesamiento finalizado correctamente.";
    }

    public void finalizarConError(String mensaje) {
        this.error = true;
        this.mensaje = mensaje;
    }


}
