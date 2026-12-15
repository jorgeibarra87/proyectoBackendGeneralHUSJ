package com.husj.general.talentohumano.service.impl;

import com.husj.general.talentohumano.model.dto.response.RetiroUsuarioTrazaDTO;
import com.husj.general.talentohumano.model.entity.RetiroUsuarioTraza;
import com.husj.general.talentohumano.repository.RetiroUsuarioTrazaJpaRepository;
import com.husj.general.talentohumano.service.RetiroUsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RetiroUsuarioServiceImpl implements RetiroUsuarioService {

    private final RetiroUsuarioTrazaJpaRepository trazaJpaRepository;

    @Override
    public RetiroUsuarioTrazaDTO registrarTraza(RetiroUsuarioTrazaDTO dto) {
        RetiroUsuarioTraza t = new RetiroUsuarioTraza();
        t.setDocumentoRetirado(dto.getDocumentoRetirado());
        t.setUsuarioRetira(dto.getUsuarioRetira());
        t.setNombreUsuarioRetira(dto.getNombreUsuarioRetira());
        t.setObservacion(dto.getObservacion());
        t.setEstado(dto.getEstado());
        t.setFechaRetiro(dto.getFechaRetiro() != null ? dto.getFechaRetiro() : LocalDateTime.now());
        t.setOculto(false);
        return toDto(trazaJpaRepository.save(t));
    }

    @Override
    public List<RetiroUsuarioTrazaDTO> listarTraza() {
        return trazaJpaRepository.findVisibles().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public RetiroUsuarioTrazaDTO obtenerTraza(Long id) {
        return trazaJpaRepository.findById(id).map(this::toDto).orElse(null);
    }

    @Override
    public void actualizarTraza(Long id, RetiroUsuarioTrazaDTO dto) {
        trazaJpaRepository.findById(id).ifPresent(e -> {
            e.setDocumentoRetirado(dto.getDocumentoRetirado());
            e.setUsuarioRetira(dto.getUsuarioRetira());
            e.setNombreUsuarioRetira(dto.getNombreUsuarioRetira());
            e.setObservacion(dto.getObservacion());
            e.setEstado(dto.getEstado());
            trazaJpaRepository.save(e);
        });
    }

    @Override
    public void eliminarTraza(Long id) {
        trazaJpaRepository.findById(id).ifPresent(e -> {
            e.setOculto(true);
            trazaJpaRepository.save(e);
        });
    }

    private RetiroUsuarioTrazaDTO toDto(RetiroUsuarioTraza e) {
        RetiroUsuarioTrazaDTO dto = new RetiroUsuarioTrazaDTO();
        dto.setId(e.getId());
        dto.setDocumentoRetirado(e.getDocumentoRetirado());
        dto.setUsuarioRetira(e.getUsuarioRetira());
        dto.setNombreUsuarioRetira(e.getNombreUsuarioRetira());
        dto.setFechaRetiro(e.getFechaRetiro());
        dto.setObservacion(e.getObservacion());
        dto.setEstado(e.getEstado());
        return dto;
    }
}
