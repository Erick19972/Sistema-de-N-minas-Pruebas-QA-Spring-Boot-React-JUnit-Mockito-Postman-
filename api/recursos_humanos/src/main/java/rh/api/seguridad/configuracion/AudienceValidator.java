package rh.api.seguridad.configuracion;

import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;

public class AudienceValidator implements OAuth2TokenValidator<Jwt> {

   @Override
    public OAuth2TokenValidatorResult validate(Jwt token) {
        if (token.getAudience().contains("qxKf7yR8cB89Cb_CPwG_cM3hbM0a")) {
            return OAuth2TokenValidatorResult.success();
        } else {
            return OAuth2TokenValidatorResult.failure(
                    new OAuth2Error("invalid_token", "The audience is not as expected, got " + token.getAudience(),
                            null));
        }
    }
}

