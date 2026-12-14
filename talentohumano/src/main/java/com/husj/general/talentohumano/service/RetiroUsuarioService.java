package com.husj.general.talentohumano.service;

import com.husj.general.talentohumano.model.dto.request.ActivarUsuarioRequest;
import com.husj.general.talentohumano.model.dto.request.RetiroUsuarioRequest;
import com.husj.general.talentohumano.model.dto.response.RetiroUsuarioTrazaDTO;

import java.util.List;

public interface RetiroUsuarioService {

    int retirar(RetiroUsuarioRequest request);

    int activar(ActivarUsuarioRequest request);

    String buscarNombreUsuario(String documento);

    List<RetiroUsuarioTrazaDTO> listarTraza();

    RetiroUsuarioTrazaDTO obtenerTraza(Long id);

    void actualizarTraza(Long id, RetiroUsuarioTrazaDTO dto);

    void eliminarTraza(Long id);
}
