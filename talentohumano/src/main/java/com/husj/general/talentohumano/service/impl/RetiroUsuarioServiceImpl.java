package com.husj.general.talentohumano.service.impl;

import com.husj.general.talentohumano.model.dto.request.ActivarUsuarioRequest;
import com.husj.general.talentohumano.model.dto.request.RetiroUsuarioRequest;
import com.husj.general.talentohumano.model.dto.response.RetiroUsuarioTrazaDTO;
import com.husj.general.talentohumano.repository.RetiroUsuarioRepository;
import com.husj.general.talentohumano.service.RetiroUsuarioService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class RetiroUsuarioServiceImpl implements RetiroUsuarioService {

    private final RetiroUsuarioRepository repository;

    @Override
    public int retirar(RetiroUsuarioRequest request) {
        String documento = request.getDocumento();
        if (documento == null || documento.isBlank()) {
            throw new IllegalArgumentException("El documento del usuario es obligatorio");
        }
        documento = documento.trim();

        int afectados = repository.retirar(documento);
        if (afectados > 0) {
            repository.registrarTraza(documento, request.getUsuarioRetira(), request.getNombreUsuarioRetira(), request.getObservacion(), "INACTIVO");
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

        int afectados = repository.activar(documento);
        if (afectados > 0) {
            repository.registrarTraza(documento, request.getUsuarioActiva(), request.getNombreUsuarioActiva(), request.getObservacion(), "ACTIVO");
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
        return repository.findNombreUsuario(documento.trim());
    }

    @Override
    public List<RetiroUsuarioTrazaDTO> listarTraza() {
        return repository.findAll();
    }

    @Override
    public RetiroUsuarioTrazaDTO obtenerTraza(Long id) {
        return repository.findById(id);
    }

    @Override
    public void actualizarTraza(Long id, RetiroUsuarioTrazaDTO dto) {
        repository.update(id, dto);
    }

    @Override
    public void eliminarTraza(Long id) {
        repository.delete(id);
    }
}
