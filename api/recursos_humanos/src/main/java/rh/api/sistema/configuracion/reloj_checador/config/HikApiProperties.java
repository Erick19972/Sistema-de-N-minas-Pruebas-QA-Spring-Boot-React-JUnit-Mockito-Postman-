package rh.api.sistema.configuracion.reloj_checador.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter @Setter
@ConfigurationProperties(prefix = "hik.api")
public class HikApiProperties {
    private String baseUrl;
    private String personInfoPath;
    private String attendancePath;

    private String appKey;
    private String appSecret;

    private String accept;
    private String contentType;

    private String signatureHeaders;

    private Integer connectTimeoutMs;
    private Integer readTimeoutMs;
    private Boolean insecureSsl;
}
