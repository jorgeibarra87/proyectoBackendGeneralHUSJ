package com.husj.general.traslados.client;

import com.husj.general.core.client.DinamicaRestClient;
import com.husj.general.traslados.model.dto.response.TrasladoResponseDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Arrays;
import java.util.List;

/**
 * Consulta los traslados internos al microservicio de Dinámica.
 */
@Component
public class TrasladosDinamicaClient {

    private final DinamicaRestClient client;

    public TrasladosDinamicaClient(DinamicaRestClient client) {
        this.client = client;
    }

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
