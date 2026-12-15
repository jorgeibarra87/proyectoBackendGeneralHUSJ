package com.husj.general.traslados.client.impl;

import com.husj.general.core.client.DinamicaRestClient;
import com.husj.general.traslados.client.TrasladosDinamicaClient;
import com.husj.general.traslados.model.dto.response.TrasladoResponseDTO;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Arrays;
import java.util.List;

/**
 * Acceso a Dinámica mediante el microservicio (REST).
 * Se activa con la propiedad dinamica.mode=rest (por defecto).
 */
@Component
@ConditionalOnProperty(name = "dinamica.mode", havingValue = "rest", matchIfMissing = true)
public class RestTrasladosDinamicaClient implements TrasladosDinamicaClient {

    private final DinamicaRestClient client;

    public RestTrasladosDinamicaClient(DinamicaRestClient client) {
        this.client = client;
    }

    @Override
    public List<TrasladoResponseDTO> listarTraslados(String fechaInicio, String fechaFin) {
        String path = UriComponentsBuilder.fromPath("/api-dinamica/traslados-internos")
                .queryParam("fechaInicio", fechaInicio)
                .queryParam("fechaFin", fechaFin)
                .build()
                .toUriString();

        ResponseEntity<TrasladoResponseDTO[]> response = client.get(path, TrasladoResponseDTO[].class);
        TrasladoResponseDTO[] body = response.getBody();
        return body != null ? Arrays.asList(body) : List.of();
    }
}
