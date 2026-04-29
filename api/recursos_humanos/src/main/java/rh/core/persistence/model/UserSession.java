package rh.core.persistence.model;

import java.time.Instant;
import java.util.Date;

import lombok.Data;

@Data
public class UserSession {


    public UserSession(Long idUser, Long id, String rfc, Instant expiryDate) {
        this.id = id;
        this.userId = idUser;
        this.rfc = rfc;
        this.expiryDate = expiryDate;
    }

    private Long id;

    private Long userId;

    private String rfc;

    private Instant expiryDate;

}