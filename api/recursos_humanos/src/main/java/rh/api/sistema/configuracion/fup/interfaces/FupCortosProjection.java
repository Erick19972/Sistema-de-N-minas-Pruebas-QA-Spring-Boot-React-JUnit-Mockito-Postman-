package rh.api.sistema.configuracion.fup.interfaces;

import java.time.LocalDate;

public interface FupCortosProjection {

    String getId();

    LocalDate getFecha();

    Integer getEstatus();

    String getClaveCT();


}
