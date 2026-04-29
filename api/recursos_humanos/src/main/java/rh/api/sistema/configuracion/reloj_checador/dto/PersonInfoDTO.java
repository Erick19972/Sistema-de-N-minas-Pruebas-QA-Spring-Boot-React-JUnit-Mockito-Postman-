package rh.api.sistema.configuracion.reloj_checador.dto;

import lombok.Data;

@Data
public class PersonInfoDTO {
    private String personID;
    private String givenName;
    private String familyName;
    private String fullName;
    private String personCode;
    private String orgIndexCode;
    private String orgName;
    private String postID;
    private String post;
}
