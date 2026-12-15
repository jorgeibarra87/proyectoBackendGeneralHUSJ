package com.husj.general.traslados.service.impl;

import com.husj.general.traslados.client.TrasladosDinamicaClient;
import com.husj.general.traslados.model.dto.response.TrasladoResponseDTO;
import com.husj.general.traslados.model.entity.TrasladoQuitado;
import com.husj.general.traslados.repository.TrasladoQuitadoJpaRepository;
import com.husj.general.traslados.service.TrasladoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
public class TrasladoServiceImpl implements TrasladoService {

    private final TrasladosDinamicaClient dinamicaClient;
    private final TrasladoQuitadoJpaRepository quitadoJpaRepository;

    public TrasladoServiceImpl(
            TrasladosDinamicaClient dinamicaClient,
            TrasladoQuitadoJpaRepository quitadoJpaRepository) {
        this.dinamicaClient = dinamicaClient;
        this.quitadoJpaRepository = quitadoJpaRepository;
    }

    @Override
    public List<TrasladoResponseDTO> listarPorRangoFechas(String fechaInicio, String fechaFin) {
        log.info("Consultando traslados internos desde urgencias entre {} y {}", fechaInicio, fechaFin);

        try {
            List<TrasladoResponseDTO> resultados = dinamicaClient.listarTraslados(fechaInicio, fechaFin);

            Set<String> quitados = quitadoJpaRepository.findAll().stream()
                    .map(TrasladoQuitado::getIdentificador)
                    .collect(Collectors.toSet());

            List<TrasladoResponseDTO> filtrados = resultados.stream()
                    .filter(dto -> dto.getOid() == null || !quitados.contains(dto.getOid()))
                    .collect(Collectors.toList());

            log.info("Total registros: {} (quitados excluidos: {})", filtrados.size(), resultados.size() - filtrados.size());
            return filtrados;
        } catch (Exception e) {
            log.error("Error al consultar traslados internos", e);
            throw new RuntimeException("Error al consultar traslados internos: " + e.getMessage(), e);
        }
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
