package com.husj.general.traslados.client.impl;

import com.husj.general.traslados.client.TrasladosDinamicaClient;
import com.husj.general.traslados.model.dto.response.TrasladoResponseDTO;
import com.husj.general.traslados.service.impl.TrasladoRowMapper;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Acceso directo a Dinámica (SQL Server) mediante JDBC.
 * Se activa con la propiedad dinamica.mode=jdbc.
 */
@Component
@ConditionalOnProperty(name = "dinamica.mode", havingValue = "jdbc")
public class JdbcTrasladosDinamicaClient implements TrasladosDinamicaClient {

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

    private final JdbcTemplate externalJdbcTemplate;

    public JdbcTrasladosDinamicaClient(@Qualifier("trasladosExternalJdbcTemplate") JdbcTemplate externalJdbcTemplate) {
        this.externalJdbcTemplate = externalJdbcTemplate;
    }

    @Override
    public List<TrasladoResponseDTO> listarTraslados(String fechaInicio, String fechaFin) {
        String startDate = parseFecha(fechaInicio).format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String endDate = parseFecha(fechaFin).format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        return externalJdbcTemplate.query(QUERY, new TrasladoRowMapper(), startDate, endDate);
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
