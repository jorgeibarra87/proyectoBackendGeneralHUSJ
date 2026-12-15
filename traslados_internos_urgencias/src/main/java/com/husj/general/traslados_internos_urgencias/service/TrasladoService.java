package com.husj.general.traslados_internos_urgencias.service;

import com.husj.general.traslados_internos_urgencias.model.dto.response.TrasladoResponseDTO;

import java.util.List;

public interface TrasladoService {

    void quitar(List<TrasladoResponseDTO> traslados);

    List<TrasladoResponseDTO> listarQuitados();

    void restaurar(List<String> oids);
}
