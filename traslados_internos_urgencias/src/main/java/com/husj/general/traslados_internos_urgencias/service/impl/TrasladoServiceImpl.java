package com.husj.general.traslados_internos_urgencias.service.impl;

import com.husj.general.traslados_internos_urgencias.model.dto.response.TrasladoResponseDTO;
import com.husj.general.traslados_internos_urgencias.model.entity.TrasladoQuitado;
import com.husj.general.traslados_internos_urgencias.repository.TrasladoQuitadoJpaRepository;
import com.husj.general.traslados_internos_urgencias.service.TrasladoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class TrasladoServiceImpl implements TrasladoService {

    private final TrasladoQuitadoJpaRepository quitadoJpaRepository;

    public TrasladoServiceImpl(TrasladoQuitadoJpaRepository quitadoJpaRepository) {
        this.quitadoJpaRepository = quitadoJpaRepository;
    }

    @Override
    public void quitar(List<TrasladoResponseDTO> traslados) {
        if (traslados == null || traslados.isEmpty()) {
            log.info("No se recibieron traslados para quitar.");
            return;
        }
        List<TrasladoQuitado> entities = traslados.stream()
                .filter(t -> t.getOid() != null && !t.getOid().isBlank())
                .map(this::toEntity)
                .collect(Collectors.toList());
        quitadoJpaRepository.saveAll(entities);
        log.info("Traslados internos quitados: {}", traslados.stream().map(TrasladoResponseDTO::getOid).toList());
    }

    @Override
    public List<TrasladoResponseDTO> listarQuitados() {
        return quitadoJpaRepository.findAllByOrderByFechaQuitadoDesc().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public void restaurar(List<String> oids) {
        if (oids == null || oids.isEmpty()) {
            log.info("No se recibieron identificadores para restaurar.");
            return;
        }
        quitadoJpaRepository.deleteAllById(oids);
        log.info("Traslados internos restaurados: {}", oids);
    }

    private TrasladoQuitado toEntity(TrasladoResponseDTO dto) {
        TrasladoQuitado e = new TrasladoQuitado();
        e.setIdentificador(dto.getOid() != null ? dto.getOid().trim() : null);
        e.setHc(dto.getHc());
        e.setNombre(dto.getNombre());
        e.setFechaAtencion(dto.getFechaAtencion());
        e.setHora(dto.getHora());
        e.setArea(dto.getArea());
        e.setDestino(dto.getDestino());
        e.setFechaQuitado(LocalDateTime.now());
        return e;
    }

    private TrasladoResponseDTO toDto(TrasladoQuitado e) {
        TrasladoResponseDTO dto = new TrasladoResponseDTO();
        dto.setOid(e.getIdentificador());
        dto.setHc(e.getHc());
        dto.setNombre(e.getNombre());
        dto.setFechaAtencion(e.getFechaAtencion());
        dto.setHora(e.getHora());
        dto.setArea(e.getArea());
        dto.setDestino(e.getDestino());
        return dto;
    }
}
