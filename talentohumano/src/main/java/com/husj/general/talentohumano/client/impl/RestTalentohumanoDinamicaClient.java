package com.husj.general.talentohumano.client.impl;

import com.husj.general.core.client.DinamicaRestClient;
import com.husj.general.talentohumano.client.TalentohumanoDinamicaClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;

import java.util.Map;

/**
 * Acceso a Dinámica mediante el microservicio (REST).
 * Se activa con la propiedad dinamica.mode=rest (por defecto).
 */
@Component
@ConditionalOnProperty(name = "dinamica.mode", havingValue = "rest", matchIfMissing = true)
public class RestTalentohumanoDinamicaClient implements TalentohumanoDinamicaClient {

    private final DinamicaRestClient client;

    public RestTalentohumanoDinamicaClient(DinamicaRestClient client) {
        this.client = client;
    }

    @Override
    public int retirarUsuario(String documento) {
        try {
            client.post("/api-dinamica/usuarios/retirar", Map.of("documento", documento), Void.class);
            return 1;
        } catch (HttpClientErrorException.NotFound e) {
            return 0;
        }
    }

    @Override
    public int activarUsuario(String documento) {
        try {
            client.post("/api-dinamica/usuarios/activar", Map.of("documento", documento), Void.class);
            return 1;
        } catch (HttpClientErrorException.NotFound e) {
            return 0;
        }
    }

    @Override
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
