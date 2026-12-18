package com.husj.general.traslados_internos_urgencias.controller;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@RestController
@RequestMapping("/api/proxy")
@CrossOrigin(origins = "*")
public class ProxyController {

    //@Value("${optimus.base.url:https://dev.husjp.duckdns.org/}")
    @Value("${optimus.base.url:https://husjp.duckdns.org/}")
    private String optimusBaseUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    @Autowired
    private HttpServletRequest request;

    @Operation(summary = "Proxy: Login")
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, Object> body) {
        return forward(optimusBaseUrl + "/api-auth/auth/login", HttpMethod.POST, body);
    }

    private ResponseEntity<?> forward(String url, HttpMethod method, Object body) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            String authHeader = request.getHeader("Authorization");
            if (authHeader != null && !authHeader.isEmpty()) {
                headers.set("Authorization", authHeader);
            }

            HttpEntity<Object> requestEntity = new HttpEntity<>(body, headers);

            ResponseEntity<Object> response = restTemplate.exchange(url, method, requestEntity, Object.class);

            HttpHeaders respHeaders = new HttpHeaders();
            response.getHeaders().forEach((k, v) -> respHeaders.putIfAbsent(k, v));
            return new ResponseEntity<>(response.getBody(), respHeaders, response.getStatusCode());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al consultar servicio externo: " + e.getMessage());
        }
    }
}
