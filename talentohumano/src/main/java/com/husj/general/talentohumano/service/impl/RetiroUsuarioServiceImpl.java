package com.husj.general.talentohumano.service.impl;

import com.husj.general.talentohumano.model.dto.request.ActivarUsuarioRequest;
import com.husj.general.talentohumano.model.dto.request.RetiroUsuarioRequest;
import com.husj.general.talentohumano.model.dto.response.RetiroUsuarioTrazaDTO;
import com.husj.general.talentohumano.model.entity.RetiroUsuarioTraza;
import com.husj.general.talentohumano.client.TalentohumanoDinamicaClient;
import com.husj.general.talentohumano.repository.RetiroUsuarioTrazaJpaRepository;
import com.husj.general.talentohumano.service.RetiroUsuarioService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class RetiroUsuarioServiceImpl implements RetiroUsuarioService {

    private final TalentohumanoDinamicaClient dinamicaClient;
    private final RetiroUsuarioTrazaJpaRepository trazaJpaRepository;

    @Override
    public int retirar(RetiroUsuarioRequest request) {
        String documento = request.getDocumento();
        if (documento == null || documento.isBlank()) {
            throw new IllegalArgumentException("El documento del usuario es obligatorio");
        }
        documento = documento.trim();

        int afectados = dinamicaClient.retirarUsuario(documento);
        if (afectados > 0) {
            registrarTraza(documento, request.getUsuarioRetira(), request.getNombreUsuarioRetira(), request.getObservacion(), "INACTIVO");
            log.info("Usuario {} retirado por {}", documento, request.getUsuarioRetira());
        } else {
            log.warn("No se encontró usuario con documento {}", documento);
        }
        return afectados;
    }

    @Override
    public int activar(ActivarUsuarioRequest request) {
        String documento = request.getDocumento();
        if (documento == null || documento.isBlank()) {
            throw new IllegalArgumentException("El documento del usuario es obligatorio");
        }
        documento = documento.trim();

        int afectados = dinamicaClient.activarUsuario(documento);
        if (afectados > 0) {
            registrarTraza(documento, request.getUsuarioActiva(), request.getNombreUsuarioActiva(), request.getObservacion(), "ACTIVO");
            log.info("Usuario {} activado por {}", documento, request.getUsuarioActiva());
        } else {
            log.warn("No se encontró usuario con documento {}", documento);
        }
        return afectados;
    }

    @Override
    public String buscarNombreUsuario(String documento) {
        if (documento == null || documento.isBlank()) {
            throw new IllegalArgumentException("El documento del usuario es obligatorio");
        }
        return dinamicaClient.buscarNombreUsuario(documento.trim());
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

    private void registrarTraza(String documento, String usuario, String nombreUsuario, String observacion, String estado) {
        RetiroUsuarioTraza t = new RetiroUsuarioTraza();
        t.setDocumentoRetirado(documento);
        t.setUsuarioRetira(usuario);
        t.setNombreUsuarioRetira(nombreUsuario);
        t.setObservacion(observacion);
        t.setEstado(estado);
        t.setFechaRetiro(LocalDateTime.now());
        t.setOculto(false);
        trazaJpaRepository.save(t);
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
