package rh.api.seguridad.configuracion;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.jwk.source.RemoteJWKSet;
import com.nimbusds.jose.proc.JWSAlgorithmFamilyJWSKeySelector;
import com.nimbusds.jose.proc.SecurityContext;
import com.nimbusds.jwt.proc.DefaultJWTProcessor;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.web.SecurityFilterChain;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import rh.api.seguridad.jwt.AuthEntryPointJwt;
import rh.api.seguridad.jwt.AuthTokenFilter;

import java.net.URL;
import java.util.Arrays;

import org.springframework.http.HttpMethod;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
@Profile("prod")
public class WebSecurityConfig {

  @Value("${jwk.set.uri}")
  private String jwk_set_uri;

  @Value("${jwk.issuer.uri}")
  private String issuerUri;

  @Autowired
  private final AuthEntryPointJwt unauthorizedHandler;

  /*
   * @Bean
   * public AuthTokenFilter authenticationJwtTokenFilter() {
   * return new AuthTokenFilter();
   * }
   */

  @Bean
  public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
    return authConfig.getAuthenticationManager();
  }

  @Bean
  public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

  @Bean
  public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    http
        .cors(Customizer.withDefaults())
        .csrf(csrf -> csrf.disable())
        .exceptionHandling(exception -> exception.authenticationEntryPoint(unauthorizedHandler))
        .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(auth -> auth
        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

        .requestMatchers("/recursos_humanos/api/usuarios/auth/login").permitAll()
            .requestMatchers("/api/auth/**").permitAll()
            .requestMatchers("/documentos/sistema/imagenes/**", "/api-docs", "/swagger-ui/**").permitAll()
            .anyRequest().authenticated())
        .oauth2ResourceServer(oauth2 -> oauth2
            .jwt(jwt -> jwt
                // .jwkSetUri(jwk_set_uri)
                .decoder(jwtDecoder())

            // .jwkSetUri("https://authdev.seduzac.gob.mx/oauth2/jwks")

            ));

    return http.build();
  }

  @Bean
  public JwtDecoder jwtDecoder() {
    try {
      // return JwtDecoders.fromIssuerLocation(issuerUri);
      // return NimbusJwtDecoder.withJwkSetUri(jwk_set_uri).build();

      DefaultJWTProcessor<com.nimbusds.jose.proc.SecurityContext> jwtProcessor = new DefaultJWTProcessor<>();

      // Aquí desactivamos la validación del typ eliminando el verificador de tipo
      // (JWSTypeVerifier)
      jwtProcessor.setJWSTypeVerifier((header, context) -> {
        // No hacer nada: acepta cualquier tipo
      });

      // Seleccionamos algoritmo (por ejemplo RS256)
      JWSAlgorithmFamilyJWSKeySelector<SecurityContext> keySelector = new JWSAlgorithmFamilyJWSKeySelector<>(
          JWSAlgorithm.Family.RSA,
          new RemoteJWKSet<>(new URL(jwk_set_uri)));

      jwtProcessor.setJWSKeySelector(keySelector);

      NimbusJwtDecoder decoder = new NimbusJwtDecoder(jwtProcessor);

      // Validaciones adicionales opcionales (issuer, etc.)
      OAuth2TokenValidator<Jwt> defaultValidator = JwtValidators.createDefault();
      decoder.setJwtValidator(defaultValidator);

      return decoder;
    } catch (Exception e) {

      e.printStackTrace();
      return NimbusJwtDecoder.withJwkSetUri(jwk_set_uri).build();
    }

  }

  @Bean
  CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration config = new CorsConfiguration();
    config.setAllowedOriginPatterns(Arrays.asList("*"));
    config.setAllowedMethods(Arrays.asList("GET", "POST", "DELETE", "PUT", "OPTIONS"));
    config.setAllowedHeaders(Arrays.asList("Content-Type", "Authorization"));
    config.setAllowCredentials(true);
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", config);
    return source;
  }

}
