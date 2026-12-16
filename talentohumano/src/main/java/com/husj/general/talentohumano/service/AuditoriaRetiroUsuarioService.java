package com.husj.general.talentohumano.service;

import com.husj.general.talentohumano.model.dto.response.AuditoriaRetiroUsuarioDTO;

import java.util.List;

public interface AuditoriaRetiroUsuarioService {

    AuditoriaRetiroUsuarioDTO registrarAuditoria(AuditoriaRetiroUsuarioDTO dto);

    List<AuditoriaRetiroUsuarioDTO> listarAuditoria();

    AuditoriaRetiroUsuarioDTO obtenerAuditoria(Long id);

    void actualizarAuditoria(Long id, AuditoriaRetiroUsuarioDTO dto);

    void eliminarAuditoria(Long id);
}
