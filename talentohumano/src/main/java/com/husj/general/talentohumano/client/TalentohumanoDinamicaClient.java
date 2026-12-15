package com.husj.general.talentohumano.client;

import com.husj.general.core.client.DinamicaRestClient;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;

import java.util.Map;

/**
 * Consulta retiro/activación de usuarios al microservicio de Dinámica.
 */
@Component
public class TalentohumanoDinamicaClient {

    private final DinamicaRestClient client;

    public TalentohumanoDinamicaClient(DinamicaRestClient client) {
        this.client = client;
    }

    public int retirarUsuario(String documento) {
        try {
            client.post("/api-dinamica/usuarios/retirar", Map.of("documento", documento), Void.class);
            return 1;
        } catch (HttpClientErrorException.NotFound e) {
            return 0;
        }
    }

    public int activarUsuario(String documento) {
        try {
            client.post("/api-dinamica/usuarios/activar", Map.of("documento", documento), Void.class);
            return 1;
        } catch (HttpClientErrorException.NotFound e) {
            return 0;
        }
    }

    public String buscarNombreUsuario(String documento) {
        try {
            ResponseEntity<Map> response = client.get("/api-dinamica/usuarios/" + documento, Map.class);
            Object nombre = response.getBody() != null ? response.getBody().get("nombre") : null;
            return nombre != null ? nombre.toString() : null;
        } catch (HttpClientErrorException.NotFound e) {
            return null;
        }
    }
}
