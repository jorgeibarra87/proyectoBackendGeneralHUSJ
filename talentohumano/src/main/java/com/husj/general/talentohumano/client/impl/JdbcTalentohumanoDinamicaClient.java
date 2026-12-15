package com.husj.general.talentohumano.client.impl;

import com.husj.general.talentohumano.client.TalentohumanoDinamicaClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Acceso directo a Dinámica (SQL Server) mediante JDBC.
 * Se activa con la propiedad dinamica.mode=jdbc.
 */
@Component
@ConditionalOnProperty(name = "dinamica.mode", havingValue = "jdbc")
public class JdbcTalentohumanoDinamicaClient implements TalentohumanoDinamicaClient {

    private static final String UPDATE_RETIRAR = "UPDATE GENUSUARIO SET USUESTADO = 4 WHERE USUNOMBRE = ?";
    private static final String UPDATE_ACTIVAR = "UPDATE GENUSUARIO SET USUESTADO = 1 WHERE USUNOMBRE = ?";
    private static final String SELECT_USUDESCRI = "SELECT USUDESCRI FROM GENUSUARIO WHERE USUNOMBRE = ?";

    private final JdbcTemplate dinamicaJdbcTemplate;

    public JdbcTalentohumanoDinamicaClient(@Qualifier("talentohumanoExternalJdbcTemplate") JdbcTemplate dinamicaJdbcTemplate) {
        this.dinamicaJdbcTemplate = dinamicaJdbcTemplate;
    }

    @Override
    public int retirarUsuario(String documento) {
        return dinamicaJdbcTemplate.update(UPDATE_RETIRAR, documento);
    }

    @Override
    public int activarUsuario(String documento) {
        return dinamicaJdbcTemplate.update(UPDATE_ACTIVAR, documento);
    }

    @Override
    public String buscarNombreUsuario(String documento) {
        List<String> list = dinamicaJdbcTemplate.query(SELECT_USUDESCRI,
                (rs, i) -> rs.getString("USUDESCRI"), documento);
        return list.isEmpty() ? null : list.get(0);
    }
}
