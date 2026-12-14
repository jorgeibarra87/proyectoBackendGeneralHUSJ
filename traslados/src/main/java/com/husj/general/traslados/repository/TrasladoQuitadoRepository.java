package com.husj.general.traslados.repository;

import com.husj.general.traslados.model.dto.response.TrasladoResponseDTO;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Repository
@Slf4j
public class TrasladoQuitadoRepository {

    private final JdbcTemplate jdbcTemplate;

    public TrasladoQuitadoRepository(@Qualifier("trasladosQuitadosJdbcTemplate") JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @PostConstruct
    public void init() {
        try {
            jdbcTemplate.execute("""
                    CREATE TABLE IF NOT EXISTS traslado_interno_quitado (
                        identificador VARCHAR(64) PRIMARY KEY,
                        hc VARCHAR(32),
                        nombre VARCHAR(255),
                        fecha_atencion VARCHAR(32),
                        hora VARCHAR(16),
                        area VARCHAR(255),
                        destino VARCHAR(255),
                        fecha_quitado TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                    )
                    """);
            log.info("Tabla traslado_interno_quitado verificada/creada en PostgreSQL.");
        } catch (Exception e) {
            log.warn("No se pudo conectar/crear la tabla de quitados en PostgreSQL: {}. La funcionalidad de quitar/restaurar no estará disponible.", e.getMessage());
        }
    }

    public Set<String> findIdentificadoresQuitados() {
        try {
            List<String> ids = jdbcTemplate.query(
                    "SELECT identificador FROM traslado_interno_quitado",
                    (rs, i) -> rs.getString("identificador"));
            return new HashSet<>(ids);
        } catch (Exception e) {
            log.warn("No se pudo consultar los traslados quitados: {}. Se listarán todos los traslados.", e.getMessage());
            return new HashSet<>();
        }
    }

    public void quitar(List<TrasladoResponseDTO> traslados) {
        for (TrasladoResponseDTO t : traslados) {
            if (t == null || t.getOid() == null || t.getOid().isBlank()) {
                continue;
            }
            jdbcTemplate.update("""
                    INSERT INTO traslado_interno_quitado
                        (identificador, hc, nombre, fecha_atencion, hora, area, destino)
                    VALUES (?, ?, ?, ?, ?, ?, ?)
                    ON CONFLICT (identificador) DO NOTHING
                    """,
                    t.getOid().trim(), t.getHc(), t.getNombre(),
                    t.getFechaAtencion(), t.getHora(), t.getArea(), t.getDestino());
        }
    }

    public List<TrasladoResponseDTO> findQuitados() {
        return jdbcTemplate.query("""
                SELECT identificador, hc, nombre, fecha_atencion, hora, area, destino
                FROM traslado_interno_quitado
                ORDER BY fecha_quitado DESC
                """, (rs, i) -> {
            TrasladoResponseDTO dto = new TrasladoResponseDTO();
            dto.setOid(rs.getString("identificador"));
            dto.setHc(rs.getString("hc"));
            dto.setNombre(rs.getString("nombre"));
            dto.setFechaAtencion(rs.getString("fecha_atencion"));
            dto.setHora(rs.getString("hora"));
            dto.setArea(rs.getString("area"));
            dto.setDestino(rs.getString("destino"));
            return dto;
        });
    }

    public void restaurar(List<String> oids) {
        for (String oid : oids) {
            if (oid != null && !oid.isBlank()) {
                jdbcTemplate.update("DELETE FROM traslado_interno_quitado WHERE identificador = ?", oid.trim());
            }
        }
    }
}
