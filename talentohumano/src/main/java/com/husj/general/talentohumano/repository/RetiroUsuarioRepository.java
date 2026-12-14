package com.husj.general.talentohumano.repository;

import com.husj.general.talentohumano.model.dto.response.RetiroUsuarioTrazaDTO;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

@Repository
@Slf4j
public class RetiroUsuarioRepository {

    private static final String UPDATE_RETIRAR = "UPDATE GENUSUARIO SET USUESTADO = 4 WHERE USUNOMBRE = ?";
    private static final String UPDATE_ACTIVAR = "UPDATE GENUSUARIO SET USUESTADO = 1 WHERE USUNOMBRE = ?";
    private static final String SELECT_USUDESCRI = "SELECT USUDESCRI FROM GENUSUARIO WHERE USUNOMBRE = ?";

    private static final String SELECT_COLUMNS =
            "id, documento_retirado, usuario_retira, nombre_usuario_retira, fecha_retiro, observacion, estado, oculto";

    private final JdbcTemplate dinamicaJdbcTemplate;
    private final JdbcTemplate trazaJdbcTemplate;

    public RetiroUsuarioRepository(
            @Qualifier("talentohumanoExternalJdbcTemplate") JdbcTemplate dinamicaJdbcTemplate,
            @Qualifier("talentohumanoTrazaJdbcTemplate") JdbcTemplate trazaJdbcTemplate) {
        this.dinamicaJdbcTemplate = dinamicaJdbcTemplate;
        this.trazaJdbcTemplate = trazaJdbcTemplate;
    }

    @PostConstruct
    public void init() {
        try {
            trazaJdbcTemplate.execute("""
                    CREATE TABLE IF NOT EXISTS retiro_usuario_traza (
                        id SERIAL PRIMARY KEY,
                        documento_retirado VARCHAR(32),
                        usuario_retira VARCHAR(32),
                        nombre_usuario_retira VARCHAR(255),
                        fecha_retiro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        observacion TEXT,
                        estado VARCHAR(16),
                        oculto BOOLEAN DEFAULT FALSE
                    )
                    """);
            trazaJdbcTemplate.execute("ALTER TABLE retiro_usuario_traza ADD COLUMN IF NOT EXISTS observacion TEXT");
            trazaJdbcTemplate.execute("ALTER TABLE retiro_usuario_traza ADD COLUMN IF NOT EXISTS estado VARCHAR(16)");
            trazaJdbcTemplate.execute("ALTER TABLE retiro_usuario_traza ADD COLUMN IF NOT EXISTS oculto BOOLEAN DEFAULT FALSE");
            log.info("Tabla retiro_usuario_traza verificada/creada en PostgreSQL.");
        } catch (Exception e) {
            log.warn("No se pudo conectar/crear la tabla de traza en PostgreSQL: {}.", e.getMessage());
        }
    }

    // ===== Dinámica (GENUSUARIO) =====

    public int retirar(String documento) {
        return dinamicaJdbcTemplate.update(UPDATE_RETIRAR, documento);
    }

    public int activar(String documento) {
        return dinamicaJdbcTemplate.update(UPDATE_ACTIVAR, documento);
    }

    public String findNombreUsuario(String documento) {
        List<String> list = dinamicaJdbcTemplate.query(SELECT_USUDESCRI,
                (rs, i) -> rs.getString("USUDESCRI"), documento);
        return list.isEmpty() ? null : list.get(0);
    }

    // ===== Traza (PostgreSQL) =====

    public void registrarTraza(String documento, String usuario, String nombreUsuario, String observacion, String estado) {
        trazaJdbcTemplate.update(
                "INSERT INTO retiro_usuario_traza (documento_retirado, usuario_retira, nombre_usuario_retira, observacion, estado) VALUES (?, ?, ?, ?, ?)",
                documento, usuario, nombreUsuario, observacion, estado);
    }

    public List<RetiroUsuarioTrazaDTO> findAll() {
        return trazaJdbcTemplate.query(
                "SELECT " + SELECT_COLUMNS + " FROM retiro_usuario_traza WHERE oculto IS NOT TRUE ORDER BY fecha_retiro DESC",
                this::mapRow);
    }

    public RetiroUsuarioTrazaDTO findById(Long id) {
        List<RetiroUsuarioTrazaDTO> list = trazaJdbcTemplate.query(
                "SELECT " + SELECT_COLUMNS + " FROM retiro_usuario_traza WHERE id = ?",
                this::mapRow, id);
        return list.isEmpty() ? null : list.get(0);
    }

    public int update(Long id, RetiroUsuarioTrazaDTO dto) {
        return trazaJdbcTemplate.update(
                "UPDATE retiro_usuario_traza SET documento_retirado = ?, usuario_retira = ?, nombre_usuario_retira = ?, observacion = ?, estado = ? WHERE id = ?",
                dto.getDocumentoRetirado(), dto.getUsuarioRetira(), dto.getNombreUsuarioRetira(), dto.getObservacion(), dto.getEstado(), id);
    }

    public int delete(Long id) {
        // Soft delete: se oculta de la vista, pero el dato se mantiene en la base.
        return trazaJdbcTemplate.update("UPDATE retiro_usuario_traza SET oculto = TRUE WHERE id = ?", id);
    }

    private RetiroUsuarioTrazaDTO mapRow(ResultSet rs, int rowNum) throws SQLException {
        RetiroUsuarioTrazaDTO dto = new RetiroUsuarioTrazaDTO();
        dto.setId(rs.getLong("id"));
        dto.setDocumentoRetirado(rs.getString("documento_retirado"));
        dto.setUsuarioRetira(rs.getString("usuario_retira"));
        dto.setNombreUsuarioRetira(rs.getString("nombre_usuario_retira"));
        dto.setFechaRetiro(rs.getObject("fecha_retiro", LocalDateTime.class));
        dto.setObservacion(rs.getString("observacion"));
        dto.setEstado(rs.getString("estado"));
        dto.setOculto(rs.getBoolean("oculto"));
        return dto;
    }
}
