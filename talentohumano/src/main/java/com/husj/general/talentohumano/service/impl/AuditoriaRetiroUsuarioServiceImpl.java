package com.husj.general.talentohumano.service.impl;

import com.husj.general.talentohumano.model.dto.response.AuditoriaRetiroUsuarioDTO;
import com.husj.general.talentohumano.model.entity.AuditoriaRetiroUsuario;
import com.husj.general.talentohumano.repository.AuditoriaRetiroUsuarioJpaRepository;
import com.husj.general.talentohumano.service.AuditoriaRetiroUsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuditoriaRetiroUsuarioServiceImpl implements AuditoriaRetiroUsuarioService {

    private final AuditoriaRetiroUsuarioJpaRepository auditoriaJpaRepository;

    @Override
    public AuditoriaRetiroUsuarioDTO registrarAuditoria(AuditoriaRetiroUsuarioDTO dto) {
        AuditoriaRetiroUsuario a = new AuditoriaRetiroUsuario();
        a.setDocumento(dto.getDocumento());
        a.setUsuarioRetirado(dto.getUsuarioRetirado() != null ? dto.getUsuarioRetirado() : dto.getDocumento());
        a.setNombreUsuarioRetirado(dto.getNombreUsuarioRetirado());
        a.setUsuarioEjecuta(dto.getUsuarioEjecuta());
        a.setNombreUsuarioEjecuta(dto.getNombreUsuarioEjecuta());
        a.setObservacion(dto.getObservacion());
        a.setAccion(dto.getAccion());
        a.setFechaRegistro(dto.getFechaRegistro() != null ? dto.getFechaRegistro() : LocalDateTime.now());
        a.setOculto(false);
        return toDto(auditoriaJpaRepository.save(a));
    }

    @Override
    public List<AuditoriaRetiroUsuarioDTO> listarAuditoria() {
        return auditoriaJpaRepository.findVisibles().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public void actualizarAuditoria(Long id, AuditoriaRetiroUsuarioDTO dto) {
        auditoriaJpaRepository.findById(id).ifPresent(a -> {
            a.setDocumento(dto.getDocumento());
            a.setUsuarioRetirado(dto.getUsuarioRetirado());
            a.setNombreUsuarioRetirado(dto.getNombreUsuarioRetirado());
            a.setUsuarioEjecuta(dto.getUsuarioEjecuta());
            a.setNombreUsuarioEjecuta(dto.getNombreUsuarioEjecuta());
            a.setObservacion(dto.getObservacion());
            a.setAccion(dto.getAccion());
            auditoriaJpaRepository.save(a);
        });
    }

    @Override
    public void eliminarAuditoria(Long id) {
        auditoriaJpaRepository.findById(id).ifPresent(a -> {
            a.setOculto(true);
            auditoriaJpaRepository.save(a);
        });
    }

    private AuditoriaRetiroUsuarioDTO toDto(AuditoriaRetiroUsuario a) {
        AuditoriaRetiroUsuarioDTO dto = new AuditoriaRetiroUsuarioDTO();
        dto.setId(a.getId());
        dto.setDocumento(a.getDocumento());
        dto.setUsuarioRetirado(a.getUsuarioRetirado());
        dto.setNombreUsuarioRetirado(a.getNombreUsuarioRetirado());
        dto.setUsuarioEjecuta(a.getUsuarioEjecuta());
        dto.setNombreUsuarioEjecuta(a.getNombreUsuarioEjecuta());
        dto.setFechaRegistro(a.getFechaRegistro());
        dto.setObservacion(a.getObservacion());
        dto.setAccion(a.getAccion());
        return dto;
    }
}
