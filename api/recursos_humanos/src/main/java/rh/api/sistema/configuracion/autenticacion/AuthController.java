package rh.api.sistema.configuracion.autenticacion;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

//@RestController
//@RequestMapping("/auth")
//@Tag(name = "Authentication Controller")
public class AuthController {

  /*  @Autowired
    private AuthService authService;

    @PostMapping("/verify-jwt")
    @Operation(summary = "Operaci\u00f3n para validar un JWT")
    public ResponseEntity<?> verifyJwt(@RequestHeader final String authorization) {
        return authService.verifyJwt(authorization);
    }
        */
}
