package com.husj.general.talentohumano.service;

import com.husj.general.talentohumano.model.dto.response.RetiroUsuarioTrazaDTO;

import java.util.List;

public interface RetiroUsuarioService {

    RetiroUsuarioTrazaDTO registrarTraza(RetiroUsuarioTrazaDTO dto);

    List<RetiroUsuarioTrazaDTO> listarTraza();

    RetiroUsuarioTrazaDTO obtenerTraza(Long id);

    void actualizarTraza(Long id, RetiroUsuarioTrazaDTO dto);

    void eliminarTraza(Long id);
}
