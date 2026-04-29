package rh.api.sistema.configuracion.organigrama.interfaces;

import lombok.Data;

@Data
public class OrganigramaRequest {
    Integer oficinasCentralesId;
    Integer regionId;
    Integer supervisionId;
    Integer escuelaId;
    Integer puestoSuperiorId;
}
