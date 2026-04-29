package rh.api.sistema.configuracion.organigrama.interfaces;

import lombok.Data;

@Data
public class OrganigramaDTO {
    private Integer puestoId;
    private Integer puestoSuperiorId;
    private String descripcion;
    private String nombre;
    private Boolean tienePersonasACargo;
}
