package com.husj.general.traslados.service.impl;

import com.husj.general.traslados.model.dto.response.TrasladoResponseDTO;
import com.husj.general.traslados.model.entity.TrasladoQuitado;
import com.husj.general.traslados.repository.TrasladoQuitadoJpaRepository;
import com.husj.general.traslados.service.TrasladoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
public class TrasladoServiceImpl implements TrasladoService {

    private final JdbcTemplate externalJdbcTemplate;
    private final TrasladoQuitadoJpaRepository quitadoJpaRepository;

    public TrasladoServiceImpl(
            @Qualifier("trasladosExternalJdbcTemplate") JdbcTemplate externalJdbcTemplate,
            TrasladoQuitadoJpaRepository quitadoJpaRepository) {
        this.externalJdbcTemplate = externalJdbcTemplate;
        this.quitadoJpaRepository = quitadoJpaRepository;
    }

    private static final String QUERY = """
            SELECT
                dbo.HCNFOLIO.OID AS OID,
                dbo.GENPACIEN.PACNUMDOC AS HC,
                RTRIM(dbo.GENPACIEN.PACPRINOM) + ' ' + RTRIM(dbo.GENPACIEN.PACSEGNOM) + ' ' + RTRIM(dbo.GENPACIEN.PACPRIAPE) + ' ' + RTRIM(dbo.GENPACIEN.PACSEGAPE) AS NOMBRE,
                FLOOR(DATEDIFF(DD, dbo.GENPACIEN.GPAFECNAC, GETDATE()) / 365) AS EDAD,
                dbo.GENDETCON.GDENOMBRE AS ENTIDAD,
                dbo.GENARESER.GASNOMBRE AS AREA,
                CONVERT(VARCHAR, dbo.HCNFOLIO.HCFECFOL, 111) AS FECHA_ATENCION,
                CONVERT(VARCHAR, dbo.HCNFOLIO.HCFECFOL, 108) AS HORA,
                dbo.HCMHC14.HCCM09N61 AS TRASLADO_INTERNO,
                dbo.HCMHC14.HCCM09N27 AS DESTINO
            FROM dbo.HCNFOLIO
                INNER JOIN dbo.GENPACIEN ON dbo.HCNFOLIO.GENPACIEN = dbo.GENPACIEN.OID
                INNER JOIN dbo.HCNTIPHIS ON dbo.HCNFOLIO.HCNTIPHIS = dbo.HCNTIPHIS.OID
                INNER JOIN dbo.GENDETCON ON dbo.HCNFOLIO.GENDETCON = dbo.GENDETCON.OID
                INNER JOIN dbo.GENARESER ON dbo.HCNFOLIO.GENARESER = dbo.GENARESER.OID
                INNER JOIN dbo.HCMHC14 ON dbo.HCNFOLIO.OID = dbo.HCMHC14.HCNFOLIO
            WHERE (dbo.HCNTIPHIS.HCCODIGO = 'HC14')
                AND (dbo.HCNFOLIO.HCFECFOL BETWEEN ? AND ?)
                AND dbo.HCMHC14.HCCM09N61 = 'SI'
                AND dbo.GENARESER.GASNOMBRE LIKE '%urge%'
            ORDER BY FECHA_ATENCION DESC
            """;

    @Override
    public List<TrasladoResponseDTO> listarPorRangoFechas(String fechaInicio, String fechaFin) {
        log.info("Consultando traslados internos desde urgencias entre {} y {}", fechaInicio, fechaFin);

        String startDate = parseFecha(fechaInicio).format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String endDate = parseFecha(fechaFin).format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        log.info("Rango SQL: BETWEEN {} AND {}", startDate, endDate);

        try {
            List<TrasladoResponseDTO> resultados = externalJdbcTemplate.query(QUERY, new TrasladoRowMapper(), startDate, endDate);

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

    private LocalDate parseFecha(String fecha) {
        if (fecha == null || fecha.isBlank()) {
            throw new IllegalArgumentException("Las fechas son obligatorias");
        }
        String value = fecha.trim();
        try {
            if (value.contains("T")) {
                return LocalDate.parse(value.substring(0, 10));
            }
            if (value.contains("/")) {
                String[] parts = value.split("/");
                if (parts[0].length() == 4) {
                    return LocalDate.of(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
                }
                return LocalDate.of(Integer.parseInt(parts[2]), Integer.parseInt(parts[1]), Integer.parseInt(parts[0]));
            }
            return LocalDate.parse(value);
        } catch (Exception e) {
            throw new IllegalArgumentException("Formato de fecha inválido: " + fecha);
        }
    }
}
