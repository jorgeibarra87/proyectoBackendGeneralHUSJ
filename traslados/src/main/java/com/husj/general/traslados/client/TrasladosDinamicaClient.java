package com.husj.general.traslados.client;

import com.husj.general.traslados.model.dto.response.TrasladoResponseDTO;

import java.util.List;

public interface TrasladosDinamicaClient {

    List<TrasladoResponseDTO> listarTraslados(String fechaInicio, String fechaFin);
}
