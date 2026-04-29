package rh.api.sistema.configuracion.autenticacion;

import com.auth0.jwk.Jwk;
import com.auth0.jwk.JwkProvider;
import com.auth0.jwk.UrlJwkProvider;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.net.MalformedURLException;
import java.net.URL;
import java.security.interfaces.RSAPublicKey;
import java.util.Base64;

//@Component
//@Slf4j
public class JwtUtils {

   /*  @Value("${url.jwks}")
    private String jkwsProvider;
    private JwkProvider jwkProvider;

    @PostConstruct
    public void init() throws MalformedURLException {
        jwkProvider = new UrlJwkProvider(new URL(jkwsProvider));
    }

    public Claims verifyToken(String token) throws Exception {

            String kid = getKidFromToken(token);
            Jwk jwk = jwkProvider.get(kid);
            RSAPublicKey publicKey = (RSAPublicKey) jwk.getPublicKey();

            return Jwts.parser()
                    .setSigningKey(publicKey)
                    .parseClaimsJws(token)
                    .getBody();

    }

    private String getKidFromToken(String token) {
        String[] parts = token.split("\\.");
        String header = parts[0];

        byte[] decodedBytes = Base64.getUrlDecoder().decode(header);
        String decodedHeader = new String(decodedBytes);

        JSONObject jsonObject = new JSONObject(decodedHeader);
        return jsonObject.getString("kid");
    }
        */
}
