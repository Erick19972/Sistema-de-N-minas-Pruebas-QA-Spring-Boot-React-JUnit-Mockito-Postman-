package rh.api.sistema.configuracion.autenticacion;

import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

//@Service
//@Slf4j
public class AuthService {

  /*   @Autowired
    private JwtUtils jwtUtils;

    public ResponseEntity<?> verifyJwt(String authorization) {

        try {
            String token = authorization.split(" ")[1];
            Claims claims = jwtUtils.verifyToken(token);

            return ResponseEntity.ok(claims);

        } catch (Exception e) {
            log.error("Ocurrio un error en metodo verifyJwt: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("JWT inválido");
        }
    }
        */
}
