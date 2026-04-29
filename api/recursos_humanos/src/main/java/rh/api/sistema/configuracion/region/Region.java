package rh.api.sistema.configuracion.region;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
public class Region {

    private Long id;

    private String numero;

    private String  direccion;

    private Long oficinasCentralesId;

    private long numeroRegion;

}
