package com.husj.general.traslados.service;

import com.husj.general.traslados.model.dto.response.TrasladoResponseDTO;

import java.util.List;

public interface TrasladoService {

    void quitar(List<TrasladoResponseDTO> traslados);

    List<TrasladoResponseDTO> listarQuitados();

    void restaurar(List<String> oids);
}
