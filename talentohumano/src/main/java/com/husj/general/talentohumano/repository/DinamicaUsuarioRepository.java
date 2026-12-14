package com.husj.general.talentohumano.repository;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Consultas directas a Dinámica (SQL Server). Se mantienen con JDBC.
 * (Pendiente: pasar por el microservicio de Dinámica en lugar de la conexión directa.)
 */
@Repository
public class DinamicaUsuarioRepository {

    private static final String UPDATE_RETIRAR = "UPDATE GENUSUARIO SET USUESTADO = 4 WHERE USUNOMBRE = ?";
    private static final String UPDATE_ACTIVAR = "UPDATE GENUSUARIO SET USUESTADO = 1 WHERE USUNOMBRE = ?";
    private static final String SELECT_USUDESCRI = "SELECT USUDESCRI FROM GENUSUARIO WHERE USUNOMBRE = ?";

    private final JdbcTemplate dinamicaJdbcTemplate;

    public DinamicaUsuarioRepository(@Qualifier("talentohumanoExternalJdbcTemplate") JdbcTemplate dinamicaJdbcTemplate) {
        this.dinamicaJdbcTemplate = dinamicaJdbcTemplate;
    }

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
}
