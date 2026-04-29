package rh.api.sistema.configuracion.fup;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class RequestFupEstatus {

    private Long id;
    private Integer estatus;

}
