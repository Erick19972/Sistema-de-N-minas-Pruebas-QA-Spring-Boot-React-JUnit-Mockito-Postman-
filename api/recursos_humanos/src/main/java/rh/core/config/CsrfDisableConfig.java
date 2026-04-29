package rh.core.config;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;

//@Configuration
public class CsrfDisableConfig {
    //@Bean
   /* public Filter csrfDisableFilter() {
        return (ServletRequest request, ServletResponse response, FilterChain chain) -> {
            HttpServletResponse httpResponse = (HttpServletResponse) response;
            httpResponse.setHeader("X-CSRF-Token", "disabled");
            chain.doFilter(request, response);
        };
    }*/
}