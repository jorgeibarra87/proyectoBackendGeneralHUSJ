package com.husj.general.core.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Cliente REST hacia el microservicio de Dinámica.
 * Reutiliza la misma URL base que el proxy de login (optimus.base.url) y reenvía
 * el header Authorization de la petición entrante.
 */
@Component
public class DinamicaRestClient {

    @Value("${optimus.base.url:https://husjp.duckdns.org/}")
    private String baseUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    public <T> ResponseEntity<T> get(String path, Class<T> responseType) {
        return restTemplate.exchange(buildUrl(path), HttpMethod.GET, new HttpEntity<>(headers()), responseType);
    }

    public <T> ResponseEntity<T> post(String path, Object body, Class<T> responseType) {
        return restTemplate.exchange(buildUrl(path), HttpMethod.POST, new HttpEntity<>(body, headers()), responseType);
    }

    private HttpHeaders headers() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs != null) {
            String auth = attrs.getRequest().getHeader("Authorization");
            if (auth != null && !auth.isBlank()) {
                headers.set("Authorization", auth);
            }
        }
        return headers;
    }

    private String buildUrl(String path) {
        String base = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        String p = path.startsWith("/") ? path : "/" + path;
        return base + p;
    }
}
